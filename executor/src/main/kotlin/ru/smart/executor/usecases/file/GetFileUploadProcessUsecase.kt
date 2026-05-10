package ru.smart.executor.usecases.file

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.common.api.entities.file.FileUploadProgressApiModel

@Service
class GetFileUploadProcessUsecase(
    private val fileGRPCClient: FileGRPCClient,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(processUUID: String) : FileUploadProgressApiModel {
        logger.info("GetFileUploadProcessUsecase executing fileGRPCClient.getUploadStatus with processUUID: $processUUID")
        return fileGRPCClient.getUploadStatus(processUUID)
    }
}