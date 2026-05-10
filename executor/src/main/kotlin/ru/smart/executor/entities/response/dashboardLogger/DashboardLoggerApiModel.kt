package ru.smart.executor.entities.response.dashboardLogger

import ru.smart.common.entities.DashboardLogEventTypeEnum
import java.util.*

data class DashboardLoggerApiModel(
    val dashboardLoggerUUID: UUID,
    val contentUUID: UUID?,
    val loggerType: DashboardLogEventTypeEnum,
    val loggerActionDate: String,
    val loggerPayload: String?,
    val created: String,
    val updated: String,
    val createdBy: String,
    val updatedBy: String
)