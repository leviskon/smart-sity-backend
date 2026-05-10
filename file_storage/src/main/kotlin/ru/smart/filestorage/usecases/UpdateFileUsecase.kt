package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.grpc.gen.FileResponse
import ru.smart.filestorage.grpc.gen.FileUploadRequest
import ru.smart.filestorage.services.MinioS3Service
import java.util.*

@Service
class UpdateFileUsecase(
    private val fileS3Repository: FileS3Repository,
    private val s3Service: MinioS3Service,
    private val translationService: TranslationService,
    private val createFileUsecase: CreateFileUsecase,
    @Value(value = "\${s3service.endpoint.common.file}")
    private val commonCreateEndpoint: String = "common/files"
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: FileUploadRequest) : FileResponse {
        logger.info("UpdateFileUsecase executing for fileUUID: ${request.fileUuid}")

        val fileDb = fileS3Repository
            .findByFileUUIDAndDeletedFalse(UUID.fromString(request.fileUuid))
            .orElseThrow {
                SmartNotFoundException(
                    translationService.translate("validation.file.not.found.by.uuid", request.fileUuid)
                )
            }

        val filePath = "$commonCreateEndpoint/${fileDb.filePath}"

        s3Service.deleteFileFromS3(filePath)

        fileDb.updatedBy = request.userUuid
        fileDb.deleted = true
        fileS3Repository.save(fileDb)

        val newFileRequest = FileUploadRequest
            .newBuilder()
            .setFileUuid(UUID.randomUUID().toString())
            .setUserUuid(request.userUuid)
            .setFileMediaType(request.fileMediaType)
            .setFilename(request.filename)
            .setContent(request.content)
            .build()

        return createFileUsecase.execute(newFileRequest)
    }

}