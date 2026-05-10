package ru.smart.executor.domain.dashboard.projections

import ru.smart.common.entities.DashboardTypeEnum
import java.sql.Timestamp
import java.util.*

interface DashboardPageProjection {
    val dashboardUUID: UUID
    val userUUID: UUID
    val dashboardName: String
    val dashboardType: DashboardTypeEnum
    val dashboardPayload: String?
    val dashboardIsOnline: Boolean
    val dashboardWidth: Int?
    val dashboardHeight: Int?
    val dashboardCode: String
    val created: Timestamp
    val updated: Timestamp

    val scheduleUUID: UUID?
    val scheduleName: String?
}