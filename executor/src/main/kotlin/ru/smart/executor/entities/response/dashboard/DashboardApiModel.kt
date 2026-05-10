package ru.smart.executor.entities.response.dashboard

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.common.api.entities.ApiModelConstants

data class DashboardApiModel(

    @Schema(description = "Dashboard uuid", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val dashboardUUID: String,

    @Schema(description = "User uuid", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val userUUID: String,

    @Schema(description = "Dashboard code", required = true)
    var dashboardCode: String,

    @Schema(description = "Dashboard name", required = true)
    var dashboardName: String,

    @Schema(description = "Dashboard payload", required = false)
    var dashboardPayload: String? = null,

    @Schema(description = "Dashboard type", required = true)
    val dashboardType: DashboardTypeEnum,

)