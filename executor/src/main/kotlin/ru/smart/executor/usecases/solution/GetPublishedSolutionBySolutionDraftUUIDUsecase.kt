package ru.smart.executor.usecases.solution

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.PublishedScreenWidgetRepository
import ru.smart.executor.dataproviders.postgres.repository.PublishedSolutionRepository
import ru.smart.executor.dataproviders.postgres.repository.PublishedSolutionScreenRepository
import ru.smart.executor.entities.response.solution.PublishedSolutionDetailApiModel
import ru.smart.executor.util.convert.toPublishedSolutionDetailApiModel
import java.util.UUID

@Service
class GetPublishedSolutionBySolutionDraftUUIDUsecase(
    private val publishedSolutionRepository: PublishedSolutionRepository,
    private val publishedSolutionScreenRepository: PublishedSolutionScreenRepository,
    private val publishedScreenWidgetRepository: PublishedScreenWidgetRepository,
    private val translationService: TranslationService,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional(readOnly = true)
    fun execute(solutionUUID: UUID) : PublishedSolutionDetailApiModel {
        logger.info("GetPublishedSolutionUsecase start executing for draft solutionUUID: $solutionUUID")
        val publishedSolution = publishedSolutionRepository
            .findBySolutionDraftUUIDAndSolutionDeletedFalse(solutionUUID)
            .orElseThrow { SmartNotFoundException(translationService.translate("validation.published.solution.not.found")) }
        val solutionScreens = publishedSolutionScreenRepository
            .findAllBySolutionUUIDAndScreenDeletedFalse(publishedSolution.solutionUUID)
        val screensWidgetsMap = solutionScreens
            .map { it.screenUUID }
            .let { screenUUIDs -> publishedScreenWidgetRepository.findAllByScreenUUIDIn(screenUUIDs).groupBy { it.screenUUID } }
        val publishedSolutionResponse = publishedSolution
            .toPublishedSolutionDetailApiModel(solutionScreens, screensWidgetsMap)
        logger.info("GetPublishedSolutionUsecase successfully executed for draft solutionUUID: $solutionUUID " +
                "found publishedSolutionUUID: ${publishedSolutionResponse.solutionUUID}")
        return publishedSolutionResponse
    }
}