package ru.smart.executor.domain.dashboardLog.projections

import java.sql.Timestamp
import java.time.LocalDate
import java.util.*

interface DashboardLogReportProjection {
    val dashboardUUID: UUID
    val dashboardName: String
    val contentUUID: UUID?
    val contentName: String?
    val logContentShowDate: LocalDate
    val logContentShowCounter: Int
    val created: Timestamp
}

