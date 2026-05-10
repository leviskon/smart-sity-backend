package ru.smart.executor.entities.response.dashboard.v2

import com.fasterxml.jackson.annotation.JsonFormat
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import java.util.*

data class DashboardApiModel(
    @Schema(description = "Dashboard UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val dashboardUUID: UUID,

    @Schema(description = "Dashboard name", required = true)
    val dashboardName: String,

    @Schema(description = "Dashboard width", required = true)
    val dashboardWidth: Int,

    @Schema(description = "Dashboard height", required = true)
    val dashboardHeight: Int,

    @Schema(description = "User UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val userUUID: UUID,

    @Schema(description = "Dashboard payload", required = false)
    val dashboardPayload: String? = null,

    @Schema(description = "Dashboard online status", required = false)
    val dashboardIsOnline: Boolean? = null,

    @Schema(description = "Dashboard code", required = true)
    val dashboardCode: String,

    @Schema(description = "Dashboard created date", required = true, example = ApiModelConstants.DATE_TIME_EXAMPLE)
    @field:JsonFormat(pattern = ApiModelConstants.DATE_TIME_FORMAT, timezone = ApiModelConstants.TIMEZONE)
    val created: Date,

    @Schema(description = "Dashboard update date", required = true, example = ApiModelConstants.DATE_TIME_EXAMPLE)
    @field:JsonFormat(pattern = ApiModelConstants.DATE_TIME_FORMAT, timezone = ApiModelConstants.TIMEZONE)
    val updated: Date,
)