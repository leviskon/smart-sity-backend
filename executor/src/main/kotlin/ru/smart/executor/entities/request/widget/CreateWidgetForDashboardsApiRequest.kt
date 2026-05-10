package ru.smart.executor.entities.request.widget

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateWidgetForDashboardsApiRequest(

    @Schema(description = "Dashboard UUIDs to create the widget for", required = true)
    val dashboardUUIDs: Set<UUID>

)