package ru.smart.filestorage.usecases

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.isNotNullOrBlank
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.grpc.gen.FileResponse
import ru.smart.filestorage.grpc.gen.FileUploadRequest
import ru.smart.filestorage.services.MinioS3Service
import java.util.*

/**
 * Загрузка на FileStorage файла пользователя
 *
 */
@Service
class CreateUserFileUsecase(
    fileRepository: FileS3Repository,
    private val s3Service: MinioS3Service,
    @Value(value = "\${s3service.endpoint.user.file}")
    private val userCreateEndpoint: String = "user/file",
    private val fileS3Repository: FileS3Repository
) : CreateFileUsecase(fileRepository, s3Service) {
    fun execute(request: FileUploadRequest) : FileResponse {

        if (!request.fileUuid.isNullOrEmpty()) {
            fileS3Repository
                .findByFileUUIDAndDeletedFalse(UUID.fromString(request.fileUuid))
                .ifPresent { file ->
                    val filePath = "${request.userUuid}/$userCreateEndpoint/${file.filePath}"

                    s3Service.deleteFileFromS3(filePath)

                    file.updatedBy = request.userUuid
                    file.deleted = true

                    fileS3Repository.save(file)
                }
        }

        val uploadRequest = FileUploadRequest
            .newBuilder()
            .setFileUuid(UUID.randomUUID().toString())
            .setUserUuid(request.userUuid)
            .setFileMediaType(request.fileMediaType)
            .setFilename(request.filename)
            .setContent(request.content)
            .build()

        return execute(uploadRequest, "${request.userUuid}/$userCreateEndpoint")
    }
}
