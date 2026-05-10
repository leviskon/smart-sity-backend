package ru.smart.identifier.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.BaseMessage
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.common.identity.UserGroupEnum
import ru.smart.identifier.dataproviders.postgres.repository.ClientRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.entities.request.user.UpdateUserApiRequest
import ru.smart.identifier.entities.response.user.UserApiModel
import ru.smart.identifier.util.toApiModel
import ru.smart.jwt.authentication.UserAuthModel
import java.util.*

/**
 * @date 22.06.2022
 * @author Savoskin
 */
@Service
class UpdateUserUsecase(
    private val translationService: TranslationService,
    private val userRepository: UserRepository,
    private val clientRepository: ClientRepository,
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(userUUID: String, request: UpdateUserApiRequest): UserApiModel {
        LOG.info("Execute UpdateUserUsecase for user with UUID: $userUUID. request: $request")

        val userUUIDFromString = UUID.fromString(userUUID)
        val clientUUID = request.clientUUID?.let { UUID.fromString(it) }

        val user = userRepository.findById(userUUIDFromString).orElseThrow {
            LOG.error("UpdateUserUsecase finished with SmartNotFoundException User not found by UUID: $userUUID. Request: $request")
            SmartNotFoundException(translationService.translate("validation.user.not.found.by.uuid", userUUID))
        }

        if (user.groupName == UserGroupEnum.DASHBOARD) {
            throw SmartBadRequestException(
                translationService.translate("validation.user.dashboard.can.not.updated")
            )
        }

        val validateMessageList = ArrayList<BaseMessage>()
        val email = request.email.trim().lowercase()
        val phone = request.userPhone?.trim()?.ifEmpty { null }

         userRepository
            .findFirstByUUIDNotAndEmailOrPhone(
                userUUID = userUUIDFromString,
                userPhone = phone,
                userEmail = email,
            ).ifPresent{
                if (it.userEmail.equals(email, ignoreCase = true)) {
                    validateMessageList.add(
                        FieldValidationMessage(
                            ApiErrorType.VALIDATION,
                            translationService.translate("validation.user.registry.email.already.exist"),
                            "email"
                        )
                    )
                }

                if (phone != null && it.userPhone.equals(phone, ignoreCase = true)) {
                    validateMessageList.add(
                        FieldValidationMessage(
                            ApiErrorType.VALIDATION,
                            translationService.translate("validation.user.registry.phone.already.exist"),
                            "userPhone"
                        )
                    )
                }
            }

        if (clientUUID != null) {
            val isClientExist = clientRepository
                .existsByClientUUIDAndClientDeletedFalse(clientUUID)

            if (!isClientExist) {
                validateMessageList.add(
                    FieldValidationMessage(
                        ApiErrorType.VALIDATION,
                        translationService.translate("validation.client.not.found"),
                        "clientUUID"
                    )
                )
            }
        }

        if (validateMessageList.isNotEmpty()) {
            LOG.error("UpdateUserUsecase finished with SmartValidationException. Request: $request, ValidateErrorsMessageList: $validateMessageList")
            throw ValidationFieldException(translationService.translate("validation.update.user"), validateMessageList)
        }

        val initiator = UserAuthModel.current
        user.userEmail = email
        user.clientUUID = clientUUID
        user.fullName = request.fullName?.trim()?.ifEmpty { null }
        user.userPhone = phone
        user.userBlocked = request.userBlocked
        user.userPayload = request.userPayload?.trim()?.ifEmpty { null }
        user.commentOnChange = request.commentOnChange?.trim()?.ifEmpty { null }
        user.updatedBy = initiator.userName
        clientUUID?.let { user.groupName = UserGroupEnum.CLIENT }

        return userRepository.save(user).toApiModel()
    }

}
