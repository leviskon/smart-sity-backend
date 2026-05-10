package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import ru.smart.common.entities.FileClientTypeEnum
import ru.smart.executor.entities.response.file.FileApiModel
import ru.smart.common.api.entities.file.FileUploadProgressApiModel
import ru.smart.executor.usecases.file.*
import java.util.*

@Service
class FileService(
    private val getClientFileUsecase: GetClientFileUsecase,
    private val getFileByFileUUIDUsecase: GetFileByFileUUIDUsecase,
    private val getUserFileUsecase: GetUserFileUsecase,
    private val getFileUploadProcessUsecase: GetFileUploadProcessUsecase,
    private val getHeaderFileUsecase: GetHeaderFileUsecase,
    private val getHeaderLinkUsecase: GetHeaderLinkUsecase,
) {

    private val logger = LogManager.getLogger(this.javaClass)

    @Deprecated("use getHeaderDashboardFile")
    fun getClientContentFile(fileUUID: String) : FileApiModel {
        logger.info("FileService.getClientContentFile executing GetClientFileUsecase by UUID: $fileUUID")
        return getClientFileUsecase.execute(fileUUID)
    }

    fun getHeaderDashboardFile (fileUUID: String) : ResponseEntity<String> {
        logger.info("FileService.getHeaderDashboardFile executing GetClientFileUsecase by UUID: $fileUUID")
        return getHeaderFileUsecase.execute(fileUUID, FileClientTypeEnum.DASHBOARD)
    }

    fun getHeaderDashboardLink (fileUUID: String) : String {
        logger.info("FileService.getHeaderDashboardLink executing GetHeaderLinkUsecase by UUID: $fileUUID")
        return getHeaderLinkUsecase.execute(fileUUID, FileClientTypeEnum.DASHBOARD)
    }

    @Deprecated("use getHeaderFile")
    fun getFileByFileUUID(fileUUID: String) : FileApiModel {
        logger.info("FileService.getFileByFileUUID executing DownloadFileUsecase by UUID: $fileUUID")
        return getFileByFileUUIDUsecase.execute(fileUUID)
    }

    fun getHeaderMediaFile(fileUUID: String) : ResponseEntity<String> {
        logger.info("FileService.getHeaderMediaFile executing GetHeaderFileUsecase by UUID: $fileUUID")
        return getHeaderFileUsecase.execute(fileUUID, FileClientTypeEnum.MEDIA)
    }

    fun getHeaderMediaLink(fileUUID: String) : String {
        logger.info("FileService.getHeaderMediaLink executing GetHeaderLinkUsecase by UUID: $fileUUID")
        return getHeaderLinkUsecase.execute(fileUUID, FileClientTypeEnum.MEDIA)
    }

    @Deprecated("use getHeaderUserFile")
    fun getUserFile(fileUUID: String) : FileApiModel  {
        logger.info("FileService.getUserFile executing GetUserFileUsecase by UUID: $fileUUID")
        return getUserFileUsecase.execute(UUID.fromString(fileUUID))
    }

    fun getHeaderUserFile(fileUUID: String) : ResponseEntity<String>  {
        logger.info("FileService.getHeaderUserFile executing GetHeaderFileUsecase by UUID: $fileUUID")
        return getHeaderFileUsecase.execute(fileUUID, FileClientTypeEnum.USER)
    }

    fun getHeaderUserLink(fileUUID: String) : String {
        logger.info("FileService.getHeaderUserLink executing GetHeaderLinkUsecase by UUID: $fileUUID")
        return getHeaderLinkUsecase.execute(fileUUID, FileClientTypeEnum.USER)
    }

    fun getFileUploadProcess(processUUID: String) : FileUploadProgressApiModel {
        logger.info("FileService.getFileUploadProcess executing GetFileUploadProcessUsecase with processUUID: $processUUID")
        return getFileUploadProcessUsecase.execute(processUUID)
    }

}
