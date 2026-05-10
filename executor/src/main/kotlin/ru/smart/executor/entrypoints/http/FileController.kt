package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import ru.smart.common.api.entities.file.FileUploadProgressApiModel
import ru.smart.executor.services.FileService
import ru.smart.executor.util.file.generateFileApiModelHttpHeader

@RestController
@Validated
@RequestMapping("/smart-city/api/v1/files")
class FileController(
    private val fileService: FileService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Deprecated("use getDashboardFile")
    @GetMapping("/{fileUUID}/client", produces = [MediaType.APPLICATION_OCTET_STREAM_VALUE])
    @Operation(summary = "Download client file by fileUUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getClientFile(
        @PathVariable fileUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<ByteArray> {
        logger.info("Host ${header.host} has got GET 'Get content client file' request by fileUUID: $fileUUID")
        val fileApiModel = fileService.getClientContentFile(fileUUID)
        val headers = fileApiModel.generateFileApiModelHttpHeader()
        logger.info("Send response after get content client file. FileApiMode: $fileApiModel")
        return ResponseEntity.ok()
            .headers(headers)
            .contentType(fileApiModel.fileMediaType)
            .contentLength(fileApiModel.fileSize)
            .body(fileApiModel.content.toByteArray())
    }

    @GetMapping("/{fileUUID}/dashboard")
    @Operation(summary = "Download dashboard file by fileUUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getDashboardFile(
        @PathVariable fileUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<String> {
        logger.info("Host ${header.host} has got GET 'Get content dashboard file' request by fileUUID: $fileUUID")
        val fileResponse = fileService.getHeaderDashboardFile(fileUUID)
        logger.info("Send response after get dashboard client file. fileResponse: $fileResponse")
        return fileResponse
    }

    @GetMapping("/{fileUUID}/dashboard-link")
    @Operation(summary = "Get dashboard link file by fileUUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getDashboardLink(
        @PathVariable fileUUID: String,
        @RequestHeader header: HttpHeaders,
    ): String {
        logger.info("Host ${header.host} has got GET 'Get content dashboard link file' request by fileUUID: $fileUUID")
        val fileResponse = fileService.getHeaderDashboardLink(fileUUID)
        logger.info("Send response after get dashboard link file. fileResponse: $fileResponse")
        return fileResponse
    }

    @Deprecated("use getRedirectByFileUUID")
    @GetMapping("/{fileUUID}", produces = [MediaType.APPLICATION_OCTET_STREAM_VALUE])
    @Operation(summary = "Download file by fileUUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getFileByFileUUID(
        @PathVariable fileUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<ByteArray> {
        logger.info("Host ${header.host} has got GET 'Get file' request by fileUUID: $fileUUID")
        val fileApiModel = fileService.getFileByFileUUID(fileUUID)
        val headers = fileApiModel.generateFileApiModelHttpHeader()
        logger.info("Send response after get file by file UUID. FileApiMode: $fileApiModel")
        return ResponseEntity.ok()
            .headers(headers)
            .contentType(fileApiModel.fileMediaType)
            .contentLength(fileApiModel.fileSize)
            .body(fileApiModel.content.toByteArray())
    }

    @GetMapping("/{fileUUID}/redirect")
    @Operation(summary = "Download file by fileUUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getRedirectByFileUUID(
        @PathVariable fileUUID: String,
        @RequestHeader header: HttpHeaders,
    ) :ResponseEntity<String> {
        logger.info("Host ${header.host} has got GET 'Get file' request by fileUUID: $fileUUID")
        val fileResponse = fileService.getHeaderMediaFile(fileUUID)
        logger.info("Send response after get header by file UUID. fileResponse: $fileResponse")
        return fileResponse
    }

    @GetMapping("/{fileUUID}/link")
    @Operation(summary = "Get link file by fileUUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getFileLink(
        @PathVariable fileUUID: String,
        @RequestHeader header: HttpHeaders,
    ): String {
        logger.info("Host ${header.host} has got GET 'Get content link file' request by fileUUID: $fileUUID")
        val fileResponse = fileService.getHeaderMediaLink(fileUUID)
        logger.info("Send response after get link file. fileResponse: $fileResponse")
        return fileResponse
    }

    @Deprecated("use getRedirectUserFile")
    @GetMapping("/{fileUUID}/users", produces = [MediaType.APPLICATION_OCTET_STREAM_VALUE])
    @Operation(summary = "Download user file by fileUUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getUserFile(
        @PathVariable fileUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<ByteArray> {
        logger.info("Host ${header.host} has got GET 'Get user file' request by fileUUID: $fileUUID")
        val fileApiModel = fileService.getUserFile(fileUUID)
        val headers = fileApiModel.generateFileApiModelHttpHeader()
        logger.info("Send response after get user file by file UUID. FileApiMode: $fileApiModel")
        return ResponseEntity.ok()
            .headers(headers)
            .contentType(fileApiModel.fileMediaType)
            .contentLength(fileApiModel.fileSize)
            .body(fileApiModel.content.toByteArray())
    }

    @GetMapping("/{fileUUID}/users-redirect")
    @Operation(summary = "Download user file by fileUUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getRedirectUserFile(
        @PathVariable fileUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<String>  {
        logger.info("Host ${header.host} has got GET 'Get user file' request by fileUUID: $fileUUID")
        val fileResponse = fileService.getHeaderUserFile(fileUUID)
        logger.info("Send response after get header by file UUID. fileResponse: $fileResponse")
        return fileResponse
    }

    @GetMapping("/{fileUUID}/users-link")
    @Operation(summary = "Download user file by fileUUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getRedirectUserLink(
        @PathVariable fileUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : String  {
        logger.info("Host ${header.host} has got GET 'Get user link' request by fileUUID: $fileUUID")
        val fileResponse = fileService.getHeaderUserLink(fileUUID)
        logger.info("Send response after get header by file UUID. fileResponse: $fileResponse")
        return fileResponse
    }

    @GetMapping("/{processUUID}/upload-process", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get file upload process", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getFileUploadProcess(
        @PathVariable processUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : FileUploadProgressApiModel {
        logger.info("Host ${header.host} has got GET 'Get file process' request by processUUID: $processUUID")
        val response = fileService.getFileUploadProcess(processUUID)
        logger.info("Send response after get file upload file process by processUUID: $processUUID. Response: $response")
        return response
    }
}