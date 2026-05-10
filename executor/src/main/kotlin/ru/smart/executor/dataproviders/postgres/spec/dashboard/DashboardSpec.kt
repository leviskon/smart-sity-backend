package ru.smart.executor.dataproviders.postgres.spec.dashboard

import ru.smart.executor.domain.common.spec.equalIfNotNull
import ru.smart.executor.domain.common.spec.inList
import ru.smart.executor.domain.common.spec.notDeleted
import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import java.util.UUID

object DashboardSpec {
    fun hasScheduleUUIDs(uuids: Collection<UUID>) = inList<SmartDashboard, UUID>("scheduleUUID", uuids)
    fun hasDashboardUUIDs(uuids: Collection<UUID>) = inList<SmartDashboard, UUID>("dashboardUUID", uuids)
    fun hasScheduleUUID(scheduleUUID: UUID?) = equalIfNotNull<SmartDashboard, UUID>("scheduleUUID", scheduleUUID)
    fun notDeleted() = notDeleted<SmartDashboard>("dashboardDeleted")
}