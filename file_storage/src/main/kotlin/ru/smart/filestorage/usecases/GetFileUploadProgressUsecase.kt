package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.TranslationService
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.common.entities.FileProcessMessageEnum
import ru.smart.filestorage.entities.FileUploadProcessApiModel
import ru.smart.filestorage.grpc.gen.FileUploadProcessResponse
import ru.smart.common.grpc.gen.FileUploadStatus
import ru.smart.filestorage.services.FileProcessService

@Service
class GetFileUploadProgressUsecase(
    private val fileProgressService: FileProcessService<String, FileUploadProcessApiModel>,
    private val translationService: TranslationService,
) {
    private val logger = LogManager.getLogger(this::class.java)

   fun execute(requestMsg: UuidRequestMsg) : FileUploadProcessResponse {
       logger.info("GetFileUploadProgressUsecase executing for request with processUUID: $requestMsg")

       return fileProgressService.getFileUploadProgress(requestMsg.uuid).let {
               when {
                   it == null -> FileUploadProcessResponse
                       .newBuilder()
                       .setProgressUUID(requestMsg.uuid)
                       .setStatus(FileUploadStatus.NOT_FOUND)
                       .setProgress(0)
                       .setMessage(translationService.translate(FileProcessMessageEnum.NOT_FOUND.messageKey))
                       .build()
                   else -> FileUploadProcessResponse
                       .newBuilder()
                       .setProgressUUID(it.processUUID)
                       .setStatus(it.processStatus)
                       .setProgress(it.progress)
                       .setMessage(translationService.translate(it.processMessage.messageKey))
                       .build()
               }
           }
   }
}