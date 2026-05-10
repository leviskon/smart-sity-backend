package ru.smart.executor.usecases.file

import org.apache.logging.log4j.LogManager
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.executor.entities.response.file.FileApiModel

@Deprecated("use GetHeaderByFileUUIDUsecase")
@Service
class GetFileByFileUUIDUsecase(
    private val fileGRPCClient: FileGRPCClient,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(fileUUID: String) : FileApiModel {
        logger.info("DownloadFileUsecase executing request by fileUUID: $fileUUID")

        val fileResponse = fileGRPCClient.downloadFile(fileUUID)
        val fileMediaType = MediaType.valueOf(fileResponse.fileMediaType)
        return FileApiModel(
            fileMediaType = fileMediaType,
            fileName = fileResponse.filename,
            content = fileResponse.content,
            filePath = fileResponse.filePath,
            fileSize = fileResponse.content.size().toLong()
        )
    }

}