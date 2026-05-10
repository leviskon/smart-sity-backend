package ru.smart.executor.entities.request.dashboardLogger

import ru.smart.common.entities.DashboardLogEventTypeEnum

data class CreateDashboardLoggerApiRequest(
    val loggerType: DashboardLogEventTypeEnum,
    val contentUUID: String? = null,
    val loggerPayload: String? = null,
    val loggerActionDate: String
)