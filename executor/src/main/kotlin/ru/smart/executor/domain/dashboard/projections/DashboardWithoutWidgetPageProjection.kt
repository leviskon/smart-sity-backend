package ru.smart.executor.domain.dashboard.projections

import ru.smart.common.entities.DashboardTypeEnum

interface DashboardWithoutWidgetPageProjection {

    val dashboardUUID: String
    val userUUID: String
    val dashboardName: String
    val dashboardType: DashboardTypeEnum
    val dashboardPayload: String?
    val dashboardCode: String

}