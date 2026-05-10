package ru.smart.filestorage.usecases

import com.google.protobuf.ByteString
import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.grpc.gen.FileResponse
import ru.smart.filestorage.services.MinioS3Service
import java.util.*

@Service
class GetFileByUUIDUsecase(
    private val fileS3Repository: FileS3Repository,
    private val translationService: TranslationService,
    private val s3Service: MinioS3Service,
    @Value(value = "\${s3service.endpoint.common.file}")
    private val commonCreateEndpoint: String = "common/files"
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: UuidRequestMsg, createEndpoint: String? = null) : FileResponse {
        logger.info("GetFileByUUIDUsecase executing for request: $request")

        val file = fileS3Repository
            .findByFileUUIDAndDeletedFalse(UUID.fromString(request.uuid))
            .orElseThrow{
                SmartValidationException(translationService.translate("validation.file.not.found.by.uuid", request.uuid))
            }

        val filePath = buildString {
            createEndpoint?.let {
                append(file.createdBy)
                append("/")
                append(createEndpoint)
            } ?: append(commonCreateEndpoint)
            append("/")
            append(file.filePath)
        }

        val publicationFilePath = buildString {
            append(s3Service.getMediaSharePath())
            append("/")
            append(filePath)
        }

        logger.info("GetFileByUUIDUsecase publicationFilePath: $filePath")

        val content = s3Service.downloadFileFromS3(filePath)

        return FileResponse
            .newBuilder()
            .setUuid(file.fileUUID.toString())
            .setFilename(file.fileName)
            .setFilePath(publicationFilePath)
            .setFileMediaType(file.fileType)
            .setContent(ByteString.copyFrom(content))
            .build()
    }
}