package ru.smart.executor.entities.request.dashboard.v2

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.Min
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
class UpdateDashboardApiRequest(
    @Schema(description = "Dashboard width", required = true)
    @field:Min(value = ApiModelConstants.Dashboard.DASHBOARD_WIDTH_MIN)
    val dashboardWidth: Int,

    @Schema(description = "Dashboard height", required = true)
    @field:Min(value = ApiModelConstants.Dashboard.DASHBOARD_HEIGHT_MIN)
    val dashboardHeight: Int,

    @Schema(description = "Dashboard name", required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.Dashboard.DASHBOARD_NAME_MAX)
    val dashboardName: String,

    @Schema(description = "Dashboard payload", required = false)
    @field:Size(max = ApiModelConstants.Dashboard.DASHBOARD_PAYLOAD_MAX)
    var dashboardPayload: String? = null,
)