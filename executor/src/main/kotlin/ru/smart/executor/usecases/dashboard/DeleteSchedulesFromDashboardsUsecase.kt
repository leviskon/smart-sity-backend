package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.executor.dataproviders.postgres.spec.dashboard.DashboardSpec
import ru.smart.executor.domain.common.spec.SpecBuilder
import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import java.util.UUID

@Service
class DeleteSchedulesFromDashboardsUsecase(
    private val dashboardRepository: DashboardRepository,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(scheduleUUIDs: Set<UUID>) {
        logger.info("DeleteSchedulesFromDashboardsUsecase start executing for scheduleUUIDs: $scheduleUUIDs")
        val spec = SpecBuilder.init<SmartDashboard>()
            .and(DashboardSpec.hasScheduleUUIDs(scheduleUUIDs))
            .build()
        val dashboards = dashboardRepository.findAll(spec)
        if (dashboards.isNotEmpty()) {
            dashboards.forEach { dashboard ->
                dashboard.scheduleUUID = null
            }
        }
        logger.info("DeleteSchedulesFromDashboardsUsecase successfully executed for scheduleUUIDs: $scheduleUUIDs")
    }
}