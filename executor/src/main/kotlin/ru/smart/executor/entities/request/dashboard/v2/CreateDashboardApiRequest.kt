package ru.smart.executor.entities.request.dashboard.v2

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.Min
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Pattern
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateDashboardApiRequest(

    @Schema(description = "Dashboard code", required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.Dashboard.DASHBOARD_CODE_MAX)
    val dashboardCode: String,

    @Schema(description = "Dashboard name", required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.Dashboard.DASHBOARD_NAME_MAX)
    val dashboardName: String,

    @Schema(description = "Dashboard width", required = true)
    @field:Min(value = ApiModelConstants.Dashboard.DASHBOARD_WIDTH_MIN)
    val dashboardWidth: Int,

    @Schema(description = "Dashboard height", required = true)
    @field:Min(value = ApiModelConstants.Dashboard.DASHBOARD_WIDTH_MIN)
    val dashboardHeight: Int,

    @Schema(description = "Dashboard password", required = true)
    @field:NotBlank
    @field:Size(
        min = ApiModelConstants.Dashboard.DASHBOARD_PASSWORD_MIN,
        max = ApiModelConstants.Dashboard.DASHBOARD_PASSWORD_MAX
    )
    val dashboardPassword: String,

    @Schema(description = "Client UUID", required = true)
    @field:Pattern(regexp = ApiModelConstants.UUID_REGEX, message = "{validation.invalid.format}")
    val clientUUID: String,

    @Schema(description = "Dashboard payload", required = false)
    @field:Size(max = ApiModelConstants.Dashboard.DASHBOARD_PAYLOAD_MAX)
    val dashboardPayload: String? = null
)