package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.filestorage.entities.FileUploadProcessApiModel
import ru.smart.filestorage.grpc.gen.StartUploadProgressRequest
import ru.smart.filestorage.services.FileProcessService

@Service
class StartUploadProgressUsecase(
    private val fileProcessService: FileProcessService<String, FileUploadProcessApiModel>,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: StartUploadProgressRequest) {
        logger.info("StartUploadProgressUsecase executing for request: $request")
        val uploadFileProcess = fileProcessService.getOrPutUploadProcess(
            processUUID = request.progressUUID,
            userUUID = request.userUuid,
            clientUUID = request.clientUUID,
            totalBytes = request.totalBytes
        )
        logger.info("StartUploadProgressUsecase executed with process: $uploadFileProcess")
    }
}