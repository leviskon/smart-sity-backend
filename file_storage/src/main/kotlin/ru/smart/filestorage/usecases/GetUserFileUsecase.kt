package ru.smart.filestorage.usecases

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.TranslationService
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.common.logger.ServiceCustomLogger
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.grpc.gen.FileResponse
import ru.smart.filestorage.services.MinioS3Service
import java.util.*

/**
 * Получение содержимого файла (Content) и ссылки на файл (FilePath) по UUID файла.
 */
@Service
class GetUserFileUsecase (
    private val translationService: TranslationService,
    private val fileRepository: FileS3Repository,
    private val s3Service: MinioS3Service,
) : GetFileByUUIDUsecase(fileRepository, translationService, s3Service) {

    @Value(value = "\${s3service.endpoint.user.file}")
    private val userCreateEndpoint: String = "user/files"
    private val LOG = ServiceCustomLogger.getLogger(GetUserFileUsecase::class.java)

    @Throws(SmartException::class)
    fun execute(request: UuidRequestMsg) : FileResponse {
        LOG.info("GetUserFileUsecase executing for request: $request")
        return execute(request, userCreateEndpoint)
    }

//    @Throws(SmartException::class)
//    fun execute(request: UuidRequestMsg) : FileResponse {
//
//        LOG.debug("Getting FileResponse. request: $request")
//
//        val userFile = fileRepository.findById(UUID.fromString(request.uuid)).orElseThrow {
//            SmartValidationException(
//                translationService.translate("validation.file.not.found.by.uuid", request.uuid)
//            )
//        }
//
//        val filePath = "${userFile.createdBy}/$userCreateEndpoint/${userFile.filePath}"
//        val publicationFilePath = "${s3Service.getMediaSharePath()}/$filePath"
//        val content = s3Service.downloadFileFromS3(filePath)
//        return FileResponse
//            .newBuilder()
//            .setUuid(userFile.fileUUID.toString())
//            .setFilename(userFile.fileName)
//            .setFilePath(publicationFilePath)
//            .setFileMediaType(userFile.fileType)
//            .setContent(ByteString.copyFrom(content))
//            .build()
//    }
}
