package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.entities.ContentCategoryEnum
import ru.smart.executor.usecases.content.CreateContentUsecase
import ru.smart.executor.usecases.content.CreateContentViaStreamUsecase
import ru.smart.executor.usecases.content.DeleteContentsUsecase
import ru.smart.executor.usecases.content.UpdateContentUsecase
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
import ru.smart.executor.usecases.content.GetContentCategoriesUsecase
import ru.smart.executor.usecases.content.GetContentCounterUsecase
import ru.smart.executor.usecases.content.GetContentPageUsecase
import ru.smart.executor.usecases.content.GetContentUsecase
import ru.smart.executor.usecases.content.GetContentsUsecase
import ru.smart.executor.util.convert.toContentWithPlaylistsApiModel
import java.util.*

@Service
class ContentService(
    private val createContentUsecase: CreateContentUsecase,
    private val getContentPageUsecase: GetContentPageUsecase,
    private val updateContentUsecase: UpdateContentUsecase,
    private val deleteContentsUsecase: DeleteContentsUsecase,
    private val getContentCounterUsecase: GetContentCounterUsecase,
    private val getContentCategoriesUsecase: GetContentCategoriesUsecase,
    private val getContentUsecase: GetContentUsecase,
    private val getContentsUsecase: GetContentsUsecase,
    private val createContentViaStreamUsecase: CreateContentViaStreamUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun getContents() : List<ContentApiModel> {
        logger.info("ContentService execute GetContentsUsecase to get all active contents")
        return getContentsUsecase.execute()
    }

    fun createDashboardContent(
        request: CreateContentApiRequest,
        uploadFile: MultipartFile,
        coverFile: MultipartFile,
    ) : ContentWithPlaylistsApiModel {
        logger.info("ContentService execute CreateDashboardContentUsecase for request: $request")
        return createContentUsecase.execute(request, uploadFile, coverFile)
    }

    fun getContentPage(
        request: ContentPageApiRequest
    ) : PageResponseApiModel<ContentPageApiModel> {
        logger.info("ContentService execute GetDashboardContentPageUsecase for request: $request")
        return getContentPageUsecase.execute(request)
    }

    fun updateDashboardContent(
        request: UpdateContentApiRequest
    ) : ContentWithPlaylistsApiModel {
        logger.info("ContentService execute UpdateDashboardContentUsecase for request: $request")
        return updateContentUsecase.execute(request).toContentWithPlaylistsApiModel()
    }

    fun deleteDashboardContents(
        contentUUIDs: Set<UUID>
    ) {
        logger.info("ContentService execute DeleteDashboardContentsUsecase by contentUUIDs: $contentUUIDs")
        deleteContentsUsecase.execute(contentUUIDs)
    }

    fun getDashboardContentCounter() : ContentCounterApiModel {
        logger.info("ContentService execute GetDashboardContentCountsUsecase by present date")
        return getContentCounterUsecase.execute()
    }

    fun getDashboardCategories() : List<EnumApiModel<ContentCategoryEnum>> {
        logger.info("ContentService execute GetDashboardContentCategoriesUsecase")
        return getContentCategoriesUsecase.execute()
    }

    fun getDashboardContent(contentUUID: UUID) : ContentWithPlaylistsApiModel {
        logger.info("ContentService execute GetDashboardContentUsecase by contentUUID: $contentUUID")
        return getContentUsecase.execute(contentUUID)
    }

    fun createContentStream(
        request: CreateContentApiRequest,
        uploadFile: MultipartFile,
        coverFile: MultipartFile,
    ) : FileUploadProgressApiModel {
        logger.info("ContentService.createContentStream executing CreateContentViaStreamUsecase for request: $request")
        return createContentViaStreamUsecase.execute(request, coverFile, uploadFile)
    }
}