package ru.smart.identifier.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.*
import ru.smart.common.rpc.toCauseInfo
import ru.smart.identifier.dataproviders.postgres.repository.TokenResetPasswordRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.entities.request.user.CreateUserApiRequest
import ru.smart.identifier.entities.response.user.UserApiModel
import ru.smart.identifier.util.toApiModel
import ru.smart.mailer.SmsClient

/**
 * @date 22.06.2022
 * @author Savoskin
 */
@Service
class RegisterMobileUserUsecase(
    private val createUserUsecase: CreateUserUsecase,
    private val createMobileTokenUsecase: CreateMobileTokenUsecase,
    private val smsClient: SmsClient,
    private val translationService: TranslationService,
    private val tokenResetPasswordRepository: TokenResetPasswordRepository,
    private val userRepository: UserRepository,
//    private val unblockBySmsUsecase: UnblockBySmsUsecase
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(request: CreateUserApiRequest): UserApiModel {


        LOG.info("Execute RegisterMobileUserUsecase. request: $request")

        validateUserName(request)
        if (request.userEmail.isNotNullOrBlank()) {
            validateUserEmail(request)
        } else {
            validateUserPhone(request)
        }

        //TODO
        //val userMailSenderOptional = userRepository.findByUserName("seem-noreply")
        //if (!userMailSenderOptional.isPresent) {
        //    throw SmartValidationException(
        //        message = translationService.translate("validation.user.registry"),
        //        fieldValidationDetails = listOf(
        //            ExceptionFieldValidationDetail(
        //                fieldName = "userMailSender",
        //                message = translationService.translate("validation.user.mail.sender.not.found")
        //            )
        //        )
        //    )
        //}

        val randomNumber = (1000..9999).random()
        try {

            val newUser = createUserUsecase.execute(request, true)

            Thread {
                if (request.userPhone != null) {
                    val result = smsClient.sendSMS(
                        request.userPhone!!.replace("^(\\+7)|\\D+", ""),
                        randomNumber.toString()
                    )
                    if (result != "") {
                        LOG.error(result)
                    }
                }
            }.start()

            if (request.userPhone != null) {
                val tokenMobile = createMobileTokenUsecase.execute(
                    request.userPhone!!,
                    randomNumber.toString()
                )
                tokenResetPasswordRepository.save(tokenMobile)
                LOG.info("The Register mobile user code was successfully save ${request.userPhone}")
            }

            //unblockBySmsUsecase.execute(userPhone, randomNumber.toString())
            newUser.userPayload = randomNumber.toString()

            return newUser.toApiModel()

        } catch (ex: SmartException) {
            throw ex
        } catch (ex: Exception) {
            throw SmartInternalErrorException("Error RegisterUser execute", ex.toCauseInfo())
        }

    }


    private fun validateUserName(request: CreateUserApiRequest) {
        val userByName = userRepository.findByUserNameAndUserDeletedFalse(request.userName)
        if (userByName.isPresent) {
            throw SmartValidationException(
                message = translationService.translate("validation.create.user"),
                fieldValidationDetails = listOf(
                    ExceptionFieldValidationDetail(
                        fieldName = "phone",
                        message = translationService.translate("validation.user.name.not.unique")
                    )
                )
            )
        }
    }

    private fun validateUserPhone(request: CreateUserApiRequest) {

        if (request.userPhone != null) {
            val userByPhone = userRepository.findByUserPhoneAndUserDeletedFalse(request.userPhone!!)
            if (userByPhone.isPresent) {
                throw SmartValidationException(
                    message = translationService.translate("validation.create.user"),
                    fieldValidationDetails = listOf(
                        ExceptionFieldValidationDetail(
                            fieldName = "phone",
                            message = translationService.translate("validation.phone.not.unique")
                        )
                    )
                )
            }
        }
    }

    private fun validateUserEmail(request: CreateUserApiRequest) {
        val userByEmail = userRepository.findByUserEmailAndUserDeletedFalse(request.userEmail)
        if (userByEmail.isPresent) {
            throw SmartValidationException(
                message = translationService.translate("validation.create.user"),
                fieldValidationDetails = listOf(
                    ExceptionFieldValidationDetail(
                        fieldName = "email",
                        message = translationService.translate("validation.email.not.unique")
                    )
                )
            )
        }
    }
}
