package ru.smart.identifier.usecases.user

import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartUnauthorizedException
import ru.smart.common.TranslationService
import ru.smart.common.grpc.gen.UserResponseMsg
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import java.util.*

/**
 * ��������� ������ ������������ �� identifier
 * @date 10.06.2023
 * @author Savoskin
 */
@Service
class GetUserGrpcUsecase(
    private val userRepository: UserRepository,
    private val translationService: TranslationService
) {

    fun execute(request: UuidRequestMsg): UserResponseMsg {

        val user = userRepository.findById(UUID.fromString(request.uuid)).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.user.not.found.by.uuid", request.uuid))
        }

        if (user.userDeleted || user.userBlocked) {
            throw SmartUnauthorizedException(translationService.translate("error.auth.invalid.credentials",
                translationService.translate("error.auth.invalid.credentials.detailed")))
        }

        return UserResponseMsg
            .newBuilder()
            .setUserUUID(user.userUUID.toString())
            .setUserName(user.userName)
            .setFullName(user.fullName)
            .setUserEmail(user.userEmail)
            .setGroupName(user.groupName.name)
            .setUserPayload(user.userPayload ?: "")
            .setComment(user.commentOnChange)
            .build()
    }

}
