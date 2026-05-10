package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import ru.smart.executor.entities.request.solution.CreateSolutionApiRequest
import ru.smart.executor.entities.request.solution.DeletePlaylistsFromScreensApiRequest
import ru.smart.executor.entities.request.solution.DeleteSolutionsRequest
import ru.smart.executor.entities.request.solution.PublishSolutionApiRequest
import ru.smart.executor.entities.request.solution.SolutionPageApiRequest
import ru.smart.executor.entities.request.solution.UpdateSolutionApiRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.solution.PublishedSolutionDetailApiModel
import ru.smart.executor.entities.response.solution.SolutionApiModel
import ru.smart.executor.entities.response.solution.SolutionDetailApiModel
import ru.smart.executor.events.DeletePlaylistsEvent
import ru.smart.executor.usecases.solution.CreateSolutionUsecase
import ru.smart.executor.usecases.solution.DeletePlaylistsFromScreensUsecase
import ru.smart.executor.usecases.solution.DeleteSolutionUsecase
import ru.smart.executor.usecases.solution.DeleteSolutionsUsecase
import ru.smart.executor.usecases.solution.GetPublishedSolutionByPublishedIdUsecase
import ru.smart.executor.usecases.solution.GetPublishedSolutionBySolutionDraftUUIDUsecase
import ru.smart.executor.usecases.solution.GetSolutionUsecase
import ru.smart.executor.usecases.solution.GetSolutionsUsecase
import ru.smart.executor.usecases.solution.PublishSolutionUsecase
import ru.smart.executor.usecases.solution.UpdateSolutionUsecase
import java.util.UUID

@Service
class SolutionService(
    private val createSolutionUsecase: CreateSolutionUsecase,
    private val getSolutionsUsecase: GetSolutionsUsecase,
    private val updateSolutionUsecase: UpdateSolutionUsecase,
    private val getSolutionUsecase: GetSolutionUsecase,
    private val deleteSolutionsUsecase: DeleteSolutionsUsecase,
    private val deleteSolutionUsecase: DeleteSolutionUsecase,
    private val publishSolutionUsecase: PublishSolutionUsecase,
    private val deletePlaylistsFromScreensUsecase: DeletePlaylistsFromScreensUsecase,
    private val getPublishedSolutionBySolutionDraftUUIDUsecase: GetPublishedSolutionBySolutionDraftUUIDUsecase,
    private val getPublishedSolutionByPublishedIdUsecase: GetPublishedSolutionByPublishedIdUsecase
) {
    private val logger = LogManager.getLogger(this::class.java)

    fun getSolution(solutionUUID: UUID) : SolutionDetailApiModel {
        logger.info("SolutionService start executing GetSolutionUsecase for solutionUUID: $solutionUUID")
        val solutionResponse = getSolutionUsecase.execute(solutionUUID)
        logger.info("SolutionService successfully executed GetSolutionUsecase for solutionUUID: $solutionUUID. Response: $solutionResponse")
        return solutionResponse
    }

    fun getSolutions(request: SolutionPageApiRequest): PageResponseApiModel<SolutionApiModel> {
        logger.info("SolutionService start executing GetSolutionsUsecase for request: $request")
        val solutionPage = getSolutionsUsecase.execute(request)
        logger.info("SolutionService successfully executed GetSolutionsUsecase for request: $request. Response: $solutionPage")
        return solutionPage
    }

    fun createSolution(request: CreateSolutionApiRequest): SolutionApiModel {
        logger.info("SolutionService start executing CreateSolutionUsecase for request: $request")
        val solutionResponse = createSolutionUsecase.execute(request)
        logger.info("SolutionService successfully executed CreateSolutionUsecase for request: $request. Response: $solutionResponse")
        return solutionResponse
    }

    fun updateSolution(
        solutionUUID: String,
        request: UpdateSolutionApiRequest
    ): SolutionDetailApiModel {
        logger.info("SolutionService start executing UpdateSolutionUsecase for solutionUUID: $solutionUUID with request: $request")
        val solutionResponse = updateSolutionUsecase.execute(solutionUUID, request)
        logger.info("SolutionService successfully executed UpdateSolutionUsecase for solutionUUID: $solutionUUID " +
                "with request: $request. Response: $solutionResponse")
        return solutionResponse
    }

    fun deleteSolutions(request: DeleteSolutionsRequest) {
        logger.info("SolutionService start executing DeleteSolutionsUsecase for request: $request")
        deleteSolutionsUsecase.execute(request)
        logger.info("SolutionService successfully executed DeleteSolutionsUsecase")
    }

    fun deleteSolution(solutionUUID: String) {
        logger.info("SolutionService start executing DeleteSolutionUsecase for solutionUUID: $solutionUUID")
        deleteSolutionUsecase.execute(solutionUUID)
        logger.info("SolutionService successfully executed DeleteSolutionUsecase for solutionUUID: $solutionUUID")
    }

    fun publishSolution(solutionUUID: String, request: PublishSolutionApiRequest) {
        logger.info("SolutionService start executing PublishSolutionUsecase for solutionUUID: $solutionUUID with request: $request")
        publishSolutionUsecase.execute(solutionUUID, request)
        logger.info("SolutionService successfully executing PublishSolutionUsecase for solutionUUID: $solutionUUID with request: $request")
    }

    fun getPublishedSolution(solutionUUID: UUID) : PublishedSolutionDetailApiModel {
        logger.info("SolutionService start executing GetPublishedSolutionUsecase for solutionUUID: $solutionUUID")
        val publishedSolution = getPublishedSolutionBySolutionDraftUUIDUsecase.execute(solutionUUID)
        logger.info("SolutionService successfully executing GetPublishedSolutionUsecase for solutionUUID: $solutionUUID with response: $publishedSolution")
        return publishedSolution
    }

    fun getPublishedSolutionByPublishedId(publishedSolutionUUID: UUID) : PublishedSolutionDetailApiModel {
        logger.info("SolutionService start executing GetPublishedSolutionByPublishedIdUsecase for published solutionUUID: $publishedSolutionUUID")
        val publishedSolution = getPublishedSolutionByPublishedIdUsecase.execute(publishedSolutionUUID)
        logger.info("SolutionService successfully executing GetPublishedSolutionByPublishedIdUsecase for published solutionUUID: $publishedSolutionUUID")
        return publishedSolution
    }

    @EventListener(DeletePlaylistsEvent::class)
    fun deletePlaylistsFromScreensEventListener(event: DeletePlaylistsEvent) {
        logger.info("SolutionService start executing DeletePlaylistsFromScreensUsecase for event: $event")
        val request = DeletePlaylistsFromScreensApiRequest(event.playlistUUIDs)
        deletePlaylistsFromScreensUsecase.execute (request)
        logger.info("SolutionService successfully executed DeletePlaylistsFromScreensUsecase for event: $event")
    }
}