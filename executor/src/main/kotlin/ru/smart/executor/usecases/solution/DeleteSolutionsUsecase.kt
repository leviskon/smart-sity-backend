package ru.smart.executor.usecases.solution

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.Timezones
import ru.smart.common.TranslationService
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.common.api.utils.toTimestampWithoutZone
import ru.smart.executor.dataproviders.postgres.entities.SmartSolution
import ru.smart.executor.dataproviders.postgres.repository.ScreenWidgetRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionScreenRepository
import ru.smart.executor.entities.request.solution.DeleteSolutionsRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID

@Service
class DeleteSolutionsUsecase(
    private val solutionRepository: SolutionRepository,
    private val solutionScreenRepository: SolutionScreenRepository,
    private val screenWidgetRepository: ScreenWidgetRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val translationService: TranslationService,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: DeleteSolutionsRequest) {
        logger.info("DeleteSolutionsUsecase start executing for request: $request")
        val userName = getUserFromContextUsecase.execute().userName
        val updatedStamp = DateTime.now(Timezones.system).toTimestampWithoutZone()

        val solutionUUIDs = request.solutionUUIDs.map{ it.toUUID() }.toSet()
        val solutions = findSolutionsOrThrow(solutionUUIDs)
        val solutionScreens = solutionScreenRepository.findAllBySolutionUUIDInAndScreenDeletedFalse(solutionUUIDs)
        val screenUUIDs = solutionScreens.map { it.screenUUID }.toSet()
        val screensWidgets = screenWidgetRepository.findAllByScreenUUIDIn(screenUUIDs)

        solutionScreens.map {
            it.screenDeleted = true
            it.updatedBy = userName
            it.updated = updatedStamp
        }

        solutions.map {
            it.updatedBy = userName
            it.solutionDeleted = true
            it.updated = updatedStamp
        }

        if (screensWidgets.isNotEmpty())
            screenWidgetRepository.deleteAllInBatch(screensWidgets)

        logger.info("DeleteSolutionsUsecase successfully executed for request: $request")
    }

    private fun findSolutionsOrThrow(solutionUUIDs: Set<UUID>) : List<SmartSolution> {
        val solutions = solutionRepository.findAllBySolutionUUIDInAndSolutionDeletedFalse(solutionUUIDs)
        val notFound = solutionUUIDs - solutions.map { it.solutionUUID }.toSet()

        if (notFound.isNotEmpty())
            throw SmartNotFoundException(
                translationService.translate("validation.solution.not.found.by.uuids", notFound))

        return solutions
    }
}