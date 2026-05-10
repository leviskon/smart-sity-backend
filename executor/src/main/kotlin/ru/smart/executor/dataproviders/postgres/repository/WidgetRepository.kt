package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.repository.CrudRepository
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.executor.dataproviders.postgres.entities.SmartWidget
import java.util.UUID

interface WidgetRepository : CrudRepository<SmartWidget, UUID> {

    fun findByDashboardUUIDAndWidgetTypeIn(
        dashboardUUID: UUID,
        widgetTypes: Set<DashboardWidgetType>,
    ) : List<SmartWidget>

    fun findByDashboardUUID(dashboardUUID: UUID) : List<SmartWidget>

    fun findAllByDashboardUUIDInAndWidgetType(dashboardUUIDs: Set<UUID>, widgetType: DashboardWidgetType) : List<SmartWidget>

    fun findAllByDashboardUUIDIn(
        dashboardUUIDs: Set<UUID>
    ) : List<SmartWidget>

}