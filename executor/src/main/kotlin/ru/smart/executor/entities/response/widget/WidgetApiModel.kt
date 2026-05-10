package ru.smart.executor.entities.response.widget

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardWidgetType
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class WidgetApiModel(
    @Schema(description = "Widget UUID", required = true)
    val widgetUUID: UUID,

    @Schema(description = "Dashboard UUID of widget", required = true)
    val dashboardUUID: UUID,

    @Schema(description = "Widget type", required = true)
    val widgetType: DashboardWidgetType,
)