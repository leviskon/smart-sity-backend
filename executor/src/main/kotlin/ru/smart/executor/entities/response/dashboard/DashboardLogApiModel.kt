package ru.smart.executor.entities.response.dashboard

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.format.annotation.DateTimeFormat
import ru.smart.common.entities.DashboardLogEventTypeEnum
import ru.smart.common.api.entities.ApiModelConstants

data class DashboardLogApiModel(
    @Schema(description = "Dashboard log event type", required = true)
    val logEventType: DashboardLogEventTypeEnum,

    @Schema(description = "Dashboard log event payload", required = true)
    val logPayload: String,

    @Schema(description = "Content show date", required = true)
    val logContentShowDate: String?,

    @Schema(description = "Content UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val contentUUID: String?,

    @Schema(description = "Content name", required = true)
    val contentName: String?,

    @Schema(description = "Dashboard UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val dashboardUUID: String,

    @Schema(description = "Dashboard log create datetime", required = true, example = ApiModelConstants.DATE_TIME_EXAMPLE)
    @field:DateTimeFormat(pattern = ApiModelConstants.DATE_TIME_FORMAT)
    val logCreated: String,
)