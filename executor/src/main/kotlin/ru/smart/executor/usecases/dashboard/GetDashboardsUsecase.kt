package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.response.dashboard.DashboardApiModel
import ru.smart.executor.util.convert.toApiModel

@Service
class GetDashboardsUsecase(
    private val dashboardRepository: DashboardRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : List<DashboardApiModel> {
        logger.info("GetDashboardsUsecase executing to get dashboards ")
        return dashboardRepository
            .findDashboardsByDashboardDeletedFalse()
            .map { it.toApiModel() }
    }

}