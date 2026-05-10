package ru.smart.executor.entities.response.dashboardLogger

import java.util.UUID

data class DashboardLogReportApiModel(
    val dashboardUUID: UUID,
    val dashboardName: String,
    val contentUUID: UUID?,
    val contentName: String?,
    val loggerShowDate: String,
    val loggerShowCounter: Int,
    val created: String,
)