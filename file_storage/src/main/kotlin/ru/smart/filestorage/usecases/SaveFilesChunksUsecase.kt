package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.TranslationService
import ru.smart.common.entities.FileProcessMessageEnum
import ru.smart.filestorage.entities.FileUploadProcessApiModel
import ru.smart.filestorage.grpc.gen.FileUploadProcessResponse
import ru.smart.common.grpc.gen.FileUploadStatus
import ru.smart.filestorage.services.FileProcessService

@Service
class SaveFilesChunksUsecase(
    private val fileProcessService: FileProcessService<String, FileUploadProcessApiModel>,
    private val translationService: TranslationService
) {

    @Value(value = "\${s3service.endpoint.client.file}")
    private val clientCreateEndpoint: String = "client/files"
    private val logger = LogManager.getLogger(this::class)

    fun execute(processUUID: String, userUUID: String) : FileUploadProcessResponse {
        logger.info("SaveFilesChunksUsecase executing to save file from chunks for process: $processUUID of client: $userUUID")

        return fileProcessService.getFileUploadProgress(processUUID)
            .let {
                val filePath = "${userUUID}/$clientCreateEndpoint"
                fileProcessService.mergeFileChunks(processUUID, userUUID, filePath)

                val message = when (it?.processMessage) {
                    null -> translationService.translate(FileProcessMessageEnum.ERROR.messageKey)
                    else -> translationService.translate(it.processMessage.messageKey)
                }

                FileUploadProcessResponse.newBuilder()
                    .setProgressUUID(it?.processUUID ?: processUUID)
                    .setStatus(it?.processStatus ?: FileUploadStatus.ERROR)
                    .setMessage(message)
                    .setProgress(it?.progress ?: 0)
                    .build()
            }
    }
}