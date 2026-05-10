package ru.smart.identifier.usecases.user

import com.google.protobuf.ByteString
import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import ru.smart.identifier.dataproviders.grpc.FileGRPCClient
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.entities.request.user.UpdateMeApiRequest
import ru.smart.identifier.entities.response.user.MeApiModel
import ru.smart.identifier.util.toMeApiModel
import java.util.*

@Service
class UpdateMeUsecase(
    private val userRepository: UserRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val fileGRPCClient: FileGRPCClient,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: UpdateMeApiRequest, avatarFile: MultipartFile?) : MeApiModel {
        val user = getUserFromContextUsecase.execute()
        logger.info("UpdateMeUsecase executing for user: $user with request: $request, fileName: ${avatarFile?.name}")

        var imageFileUUID: UUID? = null

        when {
            avatarFile != null -> {
                val fileUUID = if (user.userAvatarUUID == null) { "" } else { user.userAvatarUUID.toString() }

                val createdFileResponseUUID = fileGRPCClient.uploadUserFile(
                    fileUUID = fileUUID,
                    userUUID = user.userUUID.toString(),
                    fileMediaType = avatarFile.contentType.toString(),
                    userFileName = avatarFile.originalFilename.toString(),
                    userFileContent = ByteString.copyFrom(avatarFile.bytes)
                )

                imageFileUUID = UUID.fromString(createdFileResponseUUID)
            }
            user.userAvatarUUID != null -> {
                fileGRPCClient.deleteUserFile(user.userAvatarUUID.toString())
            }
        }

        user.fullName = request.fullName?.trim()?.ifEmpty { null }
        user.userAvatarUUID = imageFileUUID
        user.updatedBy = user.userName

        return userRepository.save(user).toMeApiModel()
    }
}
