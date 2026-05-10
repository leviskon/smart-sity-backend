package ru.smart.executor.entities.response.dashboard

import com.fasterxml.jackson.annotation.JsonFormat
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import java.util.UUID

data class DashboardPageApiModel(

    @Schema(description = "Dashboard UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val dashboardUUID: UUID,

    @Schema(description = "Dashboard name", required = true)
    val dashboardName: String,

    @Schema(description = "Schedule UUID", required = false)
    val scheduleUUID: UUID?,

    @Schema(description = "Schedule name", required = false)
    val scheduleName: String?,

    @Schema(description = "Dashboard's sizes", required = true, example = ApiModelConstants.DASHBOARD_SIZE_EXAMPLE)
    val dashboardSize: String,

    @Schema(description = "Dashboard's types", required = true, example = ApiModelConstants.DASHBOARD_SIZE_EXAMPLE)
    val dashboardType: String,

    @Schema(description = "Dashboard payload", required = false)
    val dashboardPayload: String? = null,

    @Schema(description = "Dashboard online status", required = true)
    val dashboardIsOnline: Boolean,

    @Schema(description = "Dashboard code", required = true)
    val dashboardCode: String,

    @Schema(description = "Dashboard created date", required = true, example = ApiModelConstants.DATE_TIME_EXAMPLE)
    @field:JsonFormat(pattern = ApiModelConstants.DATE_TIME_FORMAT, timezone = ApiModelConstants.TIMEZONE)
    val created: String,

    @Schema(description = "Dashboard update date", required = true, example = ApiModelConstants.DATE_TIME_EXAMPLE)
    @field:JsonFormat(pattern = ApiModelConstants.DATE_TIME_FORMAT, timezone = ApiModelConstants.TIMEZONE)
    val updated: String

)