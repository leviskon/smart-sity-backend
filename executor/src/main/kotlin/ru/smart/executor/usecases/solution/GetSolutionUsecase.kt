package ru.smart.executor.usecases.solution

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.ScreenWidgetRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionScreenRepository
import ru.smart.executor.entities.response.solution.SolutionDetailApiModel
import ru.smart.executor.util.convert.toSolutionDetailApiModel
import java.util.UUID

@Service
class GetSolutionUsecase(
    private val solutionRepository: SolutionRepository,
    private val solutionScreenRepository: SolutionScreenRepository,
    private val screenWidgetRepository: ScreenWidgetRepository,
    private val translationService: TranslationService
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional(readOnly = true)
    fun execute(solutionUUID: UUID) : SolutionDetailApiModel {
        logger.info("GetSolutionUsecase start executing for solutionUUID: $solutionUUID")
        val solution = solutionRepository
            .findBySolutionUUIDAndSolutionDeletedFalse(solutionUUID)
            .orElseThrow {
                logger.warn("GetSolutionUsecase not found solution for solutionUUID: $solutionUUID")
                SmartNotFoundException(translationService.translate("validation.solution.not.found"))
            }

        val solutionScreens = solutionScreenRepository
            .findAllBySolutionUUIDAndScreenDeletedFalse(solution.solutionUUID)

        val screensWidgetsMap = solutionScreens
            .map { it.screenUUID }.toSet()
            .let { screenUUIDs -> screenWidgetRepository
                .findAllByScreenUUIDIn(screenUUIDs).groupBy { it.screenUUID } }

        val solutionDetailApiModel = solution.toSolutionDetailApiModel(solutionScreens, screensWidgetsMap)
        logger.info("GetSolutionsUsecase successfully executed for solutionUUID: $solutionUUID")
        return solutionDetailApiModel
    }
}