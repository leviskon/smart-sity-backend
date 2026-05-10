package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.services.SolutionService
import ru.smart.executor.entities.response.solution.DashboardSolutionApiModel
import ru.smart.executor.util.convert.toDashboardSolutionApiModel
import java.util.UUID

@Service
class GetDashboardSolutionUsecase(
    private val getDashboardByIdUsecase: GetDashboardByIdUsecase,
    private val getDashboardScheduleModeSettingUsecase: GetDashboardScheduleModeSettingUsecase,
    private val solutionService: SolutionService,
) {
    private val logger = LogManager.getLogger(this::class.java)

    fun execute(dashboardUUID: UUID) : DashboardSolutionApiModel {
        logger.info("GetDashboardSolutionUsecase start executing for dashboardUUID: $dashboardUUID")
        val dashboard = getDashboardByIdUsecase.execute(dashboardUUID)
        val solutionDetail = dashboard.publishedSolutionUUID?.let { publishedSolutionUUID ->
            solutionService.getPublishedSolutionByPublishedId(publishedSolutionUUID)
        }
        val scheduleModes = getDashboardScheduleModeSettingUsecase.execute(dashboard.scheduleUUID)
        val dashboardSolution = dashboard.toDashboardSolutionApiModel(solutionDetail, scheduleModes)
        logger.info("GetDashboardSolutionUsecase successfully executed for dashboardUUID: $dashboardUUID, " +
                "found published solutionUUID: ${solutionDetail?.solutionUUID}")
        return dashboardSolution
    }
}