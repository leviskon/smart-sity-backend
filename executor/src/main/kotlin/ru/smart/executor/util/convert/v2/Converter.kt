package ru.smart.executor.util.convert.v2

import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import ru.smart.executor.domain.dashboard.projections.DashboardPageProjection
import ru.smart.executor.domain.dashboardLog.projections.DashboardLogProjection
import ru.smart.executor.entities.response.dashboard.DashboardLogApiModel
import ru.smart.executor.entities.response.dashboard.v2.DashboardApiModel
import ru.smart.executor.entities.response.dashboardLogger.DashboardLogReportApiModel
import ru.smart.executor.domain.dashboardLog.projections.DashboardLogReportProjection
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.common.api.utils.toStringFormat
import java.time.format.DateTimeFormatter

internal fun SmartDashboard.toApiModel(
    dashboardIsOnline: Boolean
) = DashboardApiModel(
    dashboardUUID = dashboardUUID,
    dashboardName = dashboardName,
    dashboardCode = dashboardCode,
    userUUID = userUUID,
    dashboardHeight = dashboardHeight,
    dashboardWidth = dashboardWidth,
    dashboardIsOnline = dashboardIsOnline,
    dashboardPayload = dashboardPayload,
    created = created,
    updated = updated
)

internal fun DashboardPageProjection.toApiModel() = DashboardApiModel(
    dashboardUUID = dashboardUUID,
    dashboardName = dashboardName,
    userUUID = userUUID,
    dashboardHeight = dashboardHeight ?: 0,
    dashboardWidth = dashboardWidth ?: 0,
    dashboardPayload = dashboardPayload,
    dashboardIsOnline = dashboardIsOnline,
    dashboardCode = dashboardCode,
    created = created,
    updated = updated,
)

internal fun DashboardLogReportProjection.toApiModel() = DashboardLogReportApiModel(
    dashboardUUID = dashboardUUID,
    dashboardName = dashboardName,
    contentUUID = contentUUID,
    contentName = contentName,
    loggerShowDate = logContentShowDate.format(DateTimeFormatter.ofPattern(ApiModelConstants.DATE_FORMAT)) ?: "",
    loggerShowCounter = logContentShowCounter,
    created = created.toLocalDateTime().toStringFormat()
)

internal fun DashboardLogProjection.toApiModel() = DashboardLogApiModel(
    dashboardUUID = dashboardUUID,
    contentUUID = contentUUID,
    contentName = contentName,
    logEventType = logEventType,
    logPayload = logPayload,
    logCreated = logCreated.toLocalDateTime().format(DateTimeFormatter.ofPattern(ApiModelConstants.DATE_TIME_FORMAT)),
    logContentShowDate = logContentShowDate?.format(DateTimeFormatter.ofPattern(ApiModelConstants.DATE_FORMAT)),
)