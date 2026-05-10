package ru.smart.executor.entities.request.dashboard

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

class UpdateDashboardApiRequest(

    @Schema(description = "Dashboard UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    @field:NotNull
    @field:Size(max = 255)
    val dashboardUUID: String,

    @Schema(description = "Dashboard name", required = true)
    @field:NotBlank
    @field:Size(max = 64)
    var dashboardName: String,

    @Schema(description = "Dashboard payload", required = false)
    var dashboardPayload: String? = null,

) {
    init {
        dashboardName = dashboardName.trim()
        dashboardPayload = dashboardPayload?.takeIf { it.isNotBlank() }?.trim()
    }
}