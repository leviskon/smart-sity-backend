package ru.smart.executor.domain.dashboardLog.projections

import ru.smart.common.entities.DashboardLogEventTypeEnum
import java.sql.Timestamp
import java.time.LocalDate

interface DashboardLogProjection {
    val logEventType: DashboardLogEventTypeEnum
    val logPayload: String
    val logContentShowDate: LocalDate?
    val contentUUID: String?
    val contentName: String?
    val dashboardUUID: String
    val logCreated: Timestamp
}