package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.entities.ContentCategoryEnum
import ru.smart.executor.entities.request.content.CreateContentApiRequest
import ru.smart.executor.entities.request.content.ContentPageApiRequest
import ru.smart.executor.entities.request.content.UpdateContentApiRequest
import ru.smart.common.api.entities.EnumApiModel
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.content.ContentApiModel
import ru.smart.executor.entities.response.content.ContentWithPlaylistsApiModel
import ru.smart.executor.entities.response.content.ContentCounterApiModel
import ru.smart.executor.entities.response.content.ContentPageApiModel
import ru.smart.common.api.entities.file.FileUploadProgressApiModel
import ru.smart.executor.services.ContentService
import ru.smart.common.api.utils.FileExtension
import ru.smart.executor.validators.annotations.video.VideoCodec
import java.util.UUID
import javax.validation.Valid
import javax.validation.constraints.NotNull

@RestController
@RequestMapping("/smart-city/api/v1/contents")
@Validated
class ContentController(
    private val contentService: ContentService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @PostMapping(
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    @Operation(
        summary = "Create content",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.CREATE')")
    fun createContent(
        @ModelAttribute @Valid request: CreateContentApiRequest,
        @RequestPart("uploadFile", required = true) @NotNull
        @VideoCodec(fieldName = "uploadFile")
        @FileExtension(fieldName = "uploadFile", extensions = FileExtension.FileType.VIDEO)
        uploadFile: MultipartFile,
        @RequestPart("coverFile", required = true) @NotNull
        @FileExtension(fieldName = "coverFile", extensions = FileExtension.FileType.IMAGE)
        coverFile: MultipartFile,
        @RequestHeader header: HttpHeaders
    ) : ContentWithPlaylistsApiModel {
        logger.info("Host ${header.host} has got POST 'Upload dashboard content' for request: $request")
        val response = contentService.createDashboardContent(request, uploadFile, coverFile)
        logger.info("Send response after upload dashboard content. DashboardContentApiModel: $response")
        return response
    }

    @PostMapping(
        "/stream",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    @Operation(
        summary = "Create content via stream",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.CREATE')")
    fun createContentStream(
        @ModelAttribute @Valid request: CreateContentApiRequest,
        @RequestPart("uploadFile", required = true) @NotNull
        @VideoCodec(fieldName = "uploadFile")
        @FileExtension(fieldName = "uploadFile", extensions = FileExtension.FileType.VIDEO)
        uploadFile: MultipartFile,
        @RequestPart("coverFile", required = true) @NotNull
        @FileExtension(fieldName = "coverFile", extensions = FileExtension.FileType.IMAGE)
        coverFile: MultipartFile,
        @RequestHeader header: HttpHeaders
    ) : FileUploadProgressApiModel {
        logger.info("Host ${header.host} has got POST 'Upload dashboard content by stream' for request: $request")
        val response =  contentService.createContentStream(request, uploadFile, coverFile)
        logger.info("Send response after upload dashboard content by stream. FileUploadProgressApiModel: $response")
        return response
    }

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get all active contents",
        security = [io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.READ')")
    fun getContents(
        @RequestHeader header: HttpHeaders
    ) : List<ContentApiModel> {
        logger.info("Host ${header.host} has got GET 'Get all active contents'")
        val contents = contentService.getContents()
        logger.info("Send response after get all active contents. List<ContentApiModel>: $contents")
        return contents
    }

    @PutMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Update content",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.UPDATE')")
    fun updateContent(
        @Valid @RequestBody request: UpdateContentApiRequest,
        @RequestHeader header: HttpHeaders
    ) : ContentWithPlaylistsApiModel {
        logger.info("Host ${header.host} has got PUT 'Update dashboard content' for request: $request")
        val dashboardContentApiModel = contentService.updateDashboardContent(request)
        logger.info("Send response after update dashboard content. DashboardContentApiModel: $dashboardContentApiModel")
        return dashboardContentApiModel
    }

    @DeleteMapping("/{contentUUIDs}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Delete contents by content UUIDs",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.DELETE')")
    fun deleteContents(
        @PathVariable contentUUIDs: Set<UUID>,
        @RequestHeader header: HttpHeaders
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got DELETE 'Delete contents' by contentUUIDs: $contentUUIDs")
        contentService.deleteDashboardContents(contentUUIDs)
        logger.info("Send response after delete dashboard content. HTTP STATUS 204 (NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/counts", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get information about dashboard counters",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getContentCounter(
        @RequestHeader header: HttpHeaders
    ) : ContentCounterApiModel {
        logger.info("Host ${header.host} has got GET 'Get dashboard content counts by present date'")
        val contentCountsApiModel = contentService.getDashboardContentCounter()
        logger.info("Send response after get dashboard content counts by present date. " +
                "DashboardContentCountsApiModel: $contentCountsApiModel")
        return contentCountsApiModel
    }

    @GetMapping("/categories", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get content categories",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getContentCategories(
        @RequestHeader header: HttpHeaders
    ) : List<EnumApiModel<ContentCategoryEnum>> {
        logger.info("Host ${header.host} has got GET 'Get dashboard content categories'")
        val dashboardContentCategories = contentService.getDashboardCategories()
        logger.info("Send response after get dashboard content categories. " +
                "List<EnumApiModel<DashboardContentCategoryEnum>>: $dashboardContentCategories")
        return dashboardContentCategories
    }

    @GetMapping("/{contentUUID}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get content by UUID",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.READ')")
    fun getContent(
        @PathVariable contentUUID: UUID,
        @RequestHeader header: HttpHeaders
    ) : ContentWithPlaylistsApiModel {
        logger.info("Host ${header.host} has got GET 'Get dashboard content by UUID' by contentUUID: $contentUUID")
        val contentWithPlaylistsApiModel = contentService.getDashboardContent(contentUUID)
        logger.info("Send response after get dashboard content by UUID. ContentWithPlaylistsApiModel: $contentWithPlaylistsApiModel")
        return contentWithPlaylistsApiModel
    }

    @GetMapping("/page", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get content page",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.READ')")
    fun getContentPage(
        @Valid @ModelAttribute request: ContentPageApiRequest,
        @RequestHeader header: HttpHeaders
    ) : PageResponseApiModel<ContentPageApiModel> {
        logger.info("Host ${header.host} has got GET 'Get content page' for request: $request")
        val pageResponseApiModel = contentService.getContentPage(request)
        logger.info("Send response after get content page. PageResponseApiModel<ContentPageApiModel>: $pageResponseApiModel")
        return pageResponseApiModel
    }
}