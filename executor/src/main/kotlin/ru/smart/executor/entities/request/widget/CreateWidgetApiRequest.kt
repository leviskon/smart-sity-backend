package ru.smart.executor.entities.request.widget

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardWidgetType
import java.util.*

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateWidgetApiRequest(
    @Schema(description = "Widget type to create", required = true)
    val widgetType: DashboardWidgetType,

    @Schema(description = "Dashboard UUID to create for widget", required = true)
    val dashboardUUID: UUID
)