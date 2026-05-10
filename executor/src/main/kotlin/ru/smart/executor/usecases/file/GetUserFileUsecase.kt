package ru.smart.executor.usecases.file

import org.apache.logging.log4j.LogManager
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.executor.entities.response.file.FileApiModel
import java.util.*

@Deprecated("use GetHeaderFileUsecase")
@Service
class GetUserFileUsecase(
    private val fileGRPCClient: FileGRPCClient,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(fileUUID: UUID) : FileApiModel {
        logger.info("GetUserFileUsecase executing with file UUID: $fileUUID")

        val fileResponse = fileGRPCClient.downloadUserFile(fileUUID.toString())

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