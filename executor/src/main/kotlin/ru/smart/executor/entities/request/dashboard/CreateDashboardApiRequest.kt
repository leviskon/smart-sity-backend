package ru.smart.executor.entities.request.dashboard

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardTypeEnum
import java.util.*
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateDashboardApiRequest(

    @Schema(description = "Dashboard code", required = true)
    @field:NotBlank
    @field:Size(max = 30)
    var dashboardCode: String,

    @Schema(description = "Dashboard name", required = true)
    @field:NotBlank
    @field:Size(max = 64)
    var dashboardName: String,

    @Schema(description = "Dashboard password", required = true)
    @field:NotNull
    @field:Size(max = 20, min = 8)
    val dashboardPassword: String,

    @Schema(description = "UUID of dashboard client", required = true)
    @field:NotNull
    val clientUUID: UUID,

    @Schema(description = "Dashboard payload", required = false)
    var dashboardPayload: String? = null,

    @Schema(description = "Dashboard type", required = true)
    @field:NotNull
    val dashboardType: DashboardTypeEnum,

    ) {
    init {
        dashboardCode = dashboardCode.trim()
        dashboardName = dashboardName.trim()
        dashboardPayload = dashboardPayload?.takeIf { it.isNotBlank() }?.trim()
    }
}