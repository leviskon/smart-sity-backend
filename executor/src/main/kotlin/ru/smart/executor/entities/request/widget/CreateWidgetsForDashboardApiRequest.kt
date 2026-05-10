package ru.smart.executor.entities.request.widget

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardWidgetType

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateWidgetsForDashboardApiRequest(
    @Schema(description = "Widget type of dashboard", required = true)
    val widgetTypes: Set<DashboardWidgetType>,
)