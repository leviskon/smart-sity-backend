package ru.smart.executor.usecases.solution

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.executor.dataproviders.postgres.repository.PublishedScreenWidgetRepository
import ru.smart.executor.dataproviders.postgres.repository.PublishedSolutionRepository
import ru.smart.executor.dataproviders.postgres.repository.PublishedSolutionScreenRepository
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.dataproviders.postgres.builders.solution.publish.PublishedSolutionBuilder
import ru.smart.executor.dataproviders.postgres.repository.ScreenWidgetRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionScreenRepository
import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import ru.smart.executor.entities.request.solution.PublishSolutionApiRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID

@Service
class PublishSolutionUsecase(
    private val solutionRepository: SolutionRepository,
    private val solutionScreenRepository: SolutionScreenRepository,
    private val screenWidgetRepository: ScreenWidgetRepository,
    private val publishedSolutionRepository: PublishedSolutionRepository,
    private val publishedSolutionScreenRepository: PublishedSolutionScreenRepository,
    private val publishedScreenWidgetRepository: PublishedScreenWidgetRepository,
    private val dashboardRepository: DashboardRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {
    private val logger = LogManager.getLogger(this::class.java)

    //TODO: Уточнить по поводу валидации размера решения и борда на котором публикуется
    @Transactional
    fun execute(solutionUUID: String, request: PublishSolutionApiRequest) {
        val user = getUserFromContextUsecase.execute()
        logger.info("PublishSolutionUsecase start executing for solutionUUID: $solutionUUID with request: $request by user: $user")
        val solutionDraft = findSolutionDraft(solutionUUID.toUUID())
        val dashboards = findDashboards(request.dashboardUUIDs)
        val solutionScreensDraft = findSolutionScreensDraft(solutionDraft.solutionUUID)
        val solutionScreenUUIDs = solutionScreensDraft.map { it.screenUUID }.toSet()
        val screensWidgetsDraft = findScreensWidgets(solutionScreenUUIDs)

        val result = PublishedSolutionBuilder
            .builder(user.userName, translationService)
            .setSolutionRepository(publishedSolutionRepository)
            .setScreenRepository(publishedSolutionScreenRepository)
            .setWidgetRepository(publishedScreenWidgetRepository)
            .createSolution(solutionDraft)
            .setDashboards(dashboards)
            .createScreensWidgets(solutionScreensDraft, screensWidgetsDraft)
            .build()
        logger.info("PublishSolutionUsecase successfully executed for solutionUUID: $solutionUUID with result: $result by user: $user")
    }

    private fun findDashboards(dashboardUUIDs: Set<String>) : List<SmartDashboard> {
        val dashboardUUIDs = dashboardUUIDs.map{ it.toUUID() }.toSet()
        return dashboardRepository
            .findAllByDashboardUUIDInAndDashboardDeletedFalse(dashboardUUIDs)
            .also { dashboards ->
                val notFound = dashboardUUIDs - dashboards.map { d -> d.dashboardUUID }.toSet()
                if (notFound.isNotEmpty()) {
                    throw SmartNotFoundException(
                        translationService.translate("validation.dashboard.not.found.by.uuids", notFound.joinToString(", ")))
                }
            }
    }

    private fun findSolutionDraft(solutionUUID: UUID) =
        solutionRepository
            .findBySolutionUUIDAndSolutionDeletedFalse(solutionUUID)
            .orElseThrow { SmartNotFoundException(translationService.translate("validation.solution.not.found")) }

    private fun findSolutionScreensDraft(solutionUUID: UUID) =
        solutionScreenRepository.findAllBySolutionUUIDAndScreenDeletedFalse(solutionUUID)

    private fun findScreensWidgets(solutionScreenUUIDs: Set<UUID>) =
        screenWidgetRepository.findAllByScreenUUIDIn(solutionScreenUUIDs)
}