package ru.smart.executor.usecases.file

import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.common.api.entities.ApiModelConstants.REDIRECT_LOCATION
import ru.smart.common.entities.FileClientTypeEnum

@Service
class GetHeaderLinkUsecase(
    private val fileGRPCClient: FileGRPCClient,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(fileUUID: String, fileClient: FileClientTypeEnum) : String {
        logger.info("DownloadFileUsecase executing request by fileUUID: $fileUUID")

        val fileResponse = when {
            fileClient.isUser() -> {
                fileGRPCClient.downloadUserFile(fileUUID)
            }
            fileClient.isDashboard() -> {
                fileGRPCClient.downloadClientFile(fileUUID)
            }
            else -> {
                fileGRPCClient.downloadFile(fileUUID)
            }
        }

        return fileResponse.filePath

    }

}