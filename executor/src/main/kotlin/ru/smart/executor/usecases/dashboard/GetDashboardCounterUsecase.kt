package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.response.dashboard.DashboardCounterApiModel

// TODO: Unit test have to be done. Smoke testing have to for date time filter
@Service
class GetDashboardCounterUsecase(
    val dashboardRepository: DashboardRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : DashboardCounterApiModel {
        logger.info("GetDashboardCounterUsecase executing to get dashboard counter from db")
        return dashboardRepository.findDashboardCounter().map { counts ->
            DashboardCounterApiModel(
                dashboardActiveCounts = counts.getDashboardActiveCount() ?: 0,
                dashboardWarnCounts = counts.getDashboardWarnCount() ?: 0
            )
        }.orElse(DashboardCounterApiModel(0, 0))
    }
}