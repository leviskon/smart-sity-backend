package ru.smart.identifier.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartException
import ru.smart.common.SmartInternalErrorException
import ru.smart.common.TranslationService
import ru.smart.common.rpc.toCauseInfo
import ru.smart.common.identity.UserGroupEnum
import ru.smart.identifier.dataproviders.postgres.entities.ResetPasswordToken
import ru.smart.identifier.dataproviders.postgres.repository.TokenResetPasswordRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.entities.request.auth.RegisterUserApiRequest
import ru.smart.identifier.entities.request.user.CreateUserApiRequest
import ru.smart.identifier.entities.response.user.UserApiModel
import ru.smart.identifier.util.toApiModel
import ru.smart.mailer.MailClient
import ru.smart.mailer.exceptions.MailClientException

/**
 * Регистрация нового пользователя, с отправкой ключа на почту для подтверждения
 *
 * @date 11.06.2024
 * @author Savoskin
 */
@Service
class RegisterUserUsecase(

    @Value("\${mail.email}")
    private val senderUserEmail: String = "default",

    @Value("\${mail.password}")
    private val sender: String = "default",

    private val createUserUsecase: CreateUserUsecase,
    private val createTokenUsecase: CreateTokenUsecase,
    private val emailClient: MailClient,
    private val translationService: TranslationService,
    private val tokenResetPasswordRepository: TokenResetPasswordRepository,
    private val userRepository: UserRepository
) {

    private val LOG = LogManager.getLogger(this::class.java)
    private var isCompleted = false

    @Throws(SmartException::class)
    fun execute(request: RegisterUserApiRequest): UserApiModel {
        LOG.info("Execute RegisterUserUsecase. request: $request")

        var token: ResetPasswordToken? = null

        val createUserRequest = CreateUserApiRequest(
            userName = request.userName,
            userPhone = request.userPhone,
            userEmail = request.userEmail,
            fullName = request.fullName,
            password = request.password,
            groupName = UserGroupEnum.USER,
        )

        val newUser = createUserUsecase.execute(createUserRequest, true)

        try {
            token = createTokenUsecase.execute(request.userEmail)
            tokenResetPasswordRepository.save(token)

            emailClient.sendHtmlToEmail(
                senderUserEmail,
                sender,
                token.userEmail!!,
                translationService.translate("label.registration.message", token.token),
                translationService.translate("label.registration.subject")
            )

            isCompleted = true

            LOG.info("The Register user command was successfully sent ${request.userEmail}")
            return newUser.toApiModel()

        } catch (ex: MailClientException) {
            LOG.error("Email sending failed while processing reset for email. Exception: MailClientException, message: ${ex.message}", ex)

            throw SmartBadRequestException(
                translationService.translate("validation.user.send.email.failed")
            )
        } catch (ex: Exception) {
            LOG.error("Error during registration process for user $request. Exception message: ${ex.message}", ex)
            throw SmartInternalErrorException(
                translationService.translate("error.auth.register.internal"),
                ex.toCauseInfo()
            )
        } finally {
            if (!isCompleted) {
                userRepository.delete(newUser)
                if (token != null) tokenResetPasswordRepository.delete(token)
            }
        }
    }
}
