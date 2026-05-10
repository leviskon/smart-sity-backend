package ru.smart.executor.entities.request.widget

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateWidgetsForDashboardsApiRequest(
    @Schema(description = "Widgets need to create", required = true)
    val widgets: Set<CreateWidgetApiRequest>
)
