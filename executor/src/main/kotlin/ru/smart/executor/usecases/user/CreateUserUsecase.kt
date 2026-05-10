package ru.smart.executor.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.BaseMessage
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartUser
import ru.smart.executor.dataproviders.postgres.repository.ClientRepository
import ru.smart.executor.dataproviders.postgres.repository.UserRepository
import ru.smart.executor.entities.request.user.CreateUserApiRequest
import ru.smart.jwt.authentication.UserAuthModel
import java.util.*
import kotlin.collections.ArrayList

//TODO check permission
/**
 * @date 22.06.2022
 * @author Savoskin
 */
@Service
class CreateUserUsecase(
    private val passwordEncoder: PasswordEncoder,
    private val userRepository: UserRepository,
    private val translationService: TranslationService,
    private val clientRepository: ClientRepository,
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(request: CreateUserApiRequest, userBlocked: Boolean): SmartUser {

        LOG.info("Execute CreateUserUsecase. request: $request")
        val validateMessageList = ArrayList<BaseMessage>()
        val email = request.userEmail.trim().lowercase()
        val phone = request.userPhone?.trim()?.ifEmpty { null }
        val userName = request.userName.trim()
        val fullName = request.fullName.trim().ifEmpty { null }

        if (request.groupName == UserGroupEnum.DASHBOARD) {
            validateMessageList.add(
                FieldValidationMessage(
                    ApiErrorType.VALIDATION,
                    translationService.translate("validation.user.dashboard.can.not.create"),
                    "groupName"
                )
            )
        }

        userRepository
            .findUniqueUser(
                userName = userName,
                userPhone = phone,
                userEmail = email,
            ).ifPresent { user ->
                if (user.userName.equals(userName, ignoreCase = true)) {
                    validateMessageList.add(
                        FieldValidationMessage(
                            ApiErrorType.VALIDATION,
                            translationService.translate("validation.user.registry.name.already.exist"),
                            "userName"
                        )
                    )
                }

                if (user.userEmail.equals(email, ignoreCase = true)) {
                    validateMessageList.add(
                        FieldValidationMessage(
                            ApiErrorType.VALIDATION,
                            translationService.translate("validation.user.registry.email.already.exist"),
                            "userEmail"
                        )
                    )
                }

                if (phone != null && user.userPhone.equals(phone, ignoreCase = true)) {
                    validateMessageList.add(
                        FieldValidationMessage(
                            ApiErrorType.VALIDATION,
                            translationService.translate("validation.user.registry.phone.already.exist"),
                             "userPhone"
                        )
                    )
                }
            }

        if (request.clientUUID != null) {
            val isClientExist = clientRepository
                .existsByClientUUIDAndClientDeletedFalse(UUID.fromString(request.clientUUID))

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

        if (request.clientUUID == null && request.groupName == UserGroupEnum.CLIENT) {
            validateMessageList.add(
                FieldValidationMessage(
                    ApiErrorType.VALIDATION,
                    translationService.translate("validation.required.field"),
                    "clientUUID"
                )
            )
        }

        if (validateMessageList.isNotEmpty()) {
            LOG.error("CreateUserUsecase finished with SmartValidationException. Request: $request, ValidateMessageList: $validateMessageList")
            throw ValidationFieldException(translationService.translate("validation.create.user"), validateMessageList)
        }

        val initiator = if (userBlocked) {
            UserAuthModel(
                userUUID = "",
                userName = userName,
                fullName = fullName,
                userEmail = email,
                groupName = request.groupName.name
            )
        } else {
            UserAuthModel.current
        }

        val pass = passwordEncoder.encode(request.password)
        val userToCreate = SmartUser(
            userName = userName,
            groupName = request.groupName,
            userPhone = phone,
            userEmail = email,
            password = pass,
            clientUUID = request.clientUUID?.let { UUID.fromString(it) },
            userBlocked = userBlocked,
            fullName = fullName,
            userPayload = "{\"about\":\"\",\"gender\":\"UNKNOWN\"}",
            commentOnChange = "created by ${initiator.userName}",
            createdBy = initiator.userName,
            updatedBy = initiator.userName
        )
        return userRepository.save(userToCreate)
    }

}
