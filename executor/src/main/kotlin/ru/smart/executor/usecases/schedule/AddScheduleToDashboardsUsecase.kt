package ru.smart.executor.usecases.schedule

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.Timezones
import ru.smart.common.TranslationService
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.common.api.utils.toTimestampWithoutZone
import ru.smart.executor.dataproviders.postgres.repository.ScheduleRepository
import ru.smart.executor.dataproviders.postgres.spec.dashboard.DashboardSpec
import ru.smart.executor.dataproviders.postgres.spec.dashboard.DashboardSpec.hasDashboardUUIDs
import ru.smart.executor.domain.common.spec.SpecBuilder
import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.request.schedule.AddScheduleToDashboardsRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID

@Service
class AddScheduleToDashboardsUsecase(
    private val dashboardRepository: DashboardRepository,
    private val scheduleRepository: ScheduleRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(scheduleUUID: UUID, request: AddScheduleToDashboardsRequest) {
        logger.info("AddScheduleToDashboardsUsecase start executing for scheduleUUID: $scheduleUUID with request: $request")
        val user = getUserFromContextUsecase.execute()

        val schedule = scheduleRepository
            .findById(scheduleUUID)
            .orElseThrow { SmartNotFoundException(translationService.translate("validation.schedule.not.found")) }

        val dashboardUUIDs = request.dashboardUUIDs.map { it.toUUID() }.toSet()
        val spec = getDashboardSpec(scheduleUUID, dashboardUUIDs)
        val dashboards = dashboardRepository.findAll(spec)

        if (dashboards.isNotEmpty()) {
            val now = DateTime.now(Timezones.system).toTimestampWithoutZone()
            dashboards.forEach { dashboard ->
                val shouldBeAttached = dashboard.dashboardUUID in dashboardUUIDs
                val newScheduleUUID = if (shouldBeAttached) { schedule.scheduleUUID } else { null }

                if (dashboard.scheduleUUID != newScheduleUUID) {
                    dashboard.scheduleUUID = newScheduleUUID
                    dashboard.updatedBy = user.userName
                    dashboard.updated = now
                }
            }
        }

        logger.info("AddScheduleToDashboardsUsecase successfully executed for scheduleUUID: $scheduleUUID")
    }

    private fun getDashboardSpec(scheduleUUID: UUID, dashboardUUIDs: Set<UUID>) : Specification<SmartDashboard> {
        val orSpec = SpecBuilder
            .init<SmartDashboard>()
            .or(DashboardSpec.hasScheduleUUID(scheduleUUID))
            .or(hasDashboardUUIDs(dashboardUUIDs))
            .build()

        return SpecBuilder
            .init<SmartDashboard>()
            .and(DashboardSpec.notDeleted())
            .and(orSpec)
            .build()!!
    }
}