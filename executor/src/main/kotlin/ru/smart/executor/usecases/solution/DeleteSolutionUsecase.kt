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
import ru.smart.executor.dataproviders.postgres.repository.ScreenWidgetRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionScreenRepository
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.sql.Timestamp
import java.time.Instant

@Service
class DeleteSolutionUsecase(
    private val solutionRepository: SolutionRepository,
    private val solutionScreenRepository: SolutionScreenRepository,
    private val screenWidgetRepository: ScreenWidgetRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(solutionUUID: String) {
        logger.info("DeleteSolutionUsecase start executing for solutionUUID: $solutionUUID")
        val userName = getUserFromContextUsecase.execute().userName
        val nowStamp = Timestamp.from(Instant.now())
        val solution = solutionRepository
            .findBySolutionUUIDAndSolutionDeletedFalse(solutionUUID.toUUID())
            .orElseThrow { SmartNotFoundException(translationService.translate("validation.solution.not.found")) }
        val solutionScreens = solutionScreenRepository
            .findAllBySolutionUUIDAndScreenDeletedFalse(solution.solutionUUID)
        val screensWidgets = screenWidgetRepository
            .findAllByScreenUUIDIn(solutionScreens.map { it.screenUUID }.toSet())

        solutionScreens.forEach { screen ->
            screen.screenDeleted = true
            screen.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
            screen.updatedBy = userName
        }

        if (screensWidgets.isNotEmpty())
            screenWidgetRepository.deleteAllInBatch(screensWidgets)

        solution.solutionDeleted = true
        solution.updatedBy = userName
        solution.updated = nowStamp
        logger.info("DeleteSolutionUsecase successfully executed for solutionUUID: $solutionUUID")
    }
}