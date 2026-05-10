package ru.smart.executor.usecases.file

import org.apache.logging.log4j.LogManager
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.entities.response.file.FileApiModel
import java.util.*

@Deprecated("use GetHeaderFileUsecase")
@Service
class GetClientFileUsecase(
    private val fileGRPCClient: FileGRPCClient,
    private val contentRepository: ContentRepository,
    private val translationService: TranslationService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(fileUUID: String) : FileApiModel {
        logger.info("DownloadFileUsecase executing request by fileUUID: $fileUUID")

        contentRepository
            .existsByFileUUIDOrCoverUUIDAndContentDeletedFalse(
                UUID.fromString(fileUUID),
                UUID.fromString(fileUUID)
            ).takeIf { !it }
            ?.also { throw SmartNotFoundException(
                translationService.translate("validation.file.not.found.by.uuid", fileUUID)
            )}

        val fileResponse = fileGRPCClient.downloadClientFile(fileUUID)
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