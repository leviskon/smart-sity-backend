package ru.smart.executor.entities.response.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.JsonNode
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.common.api.entities.ApiModelConstants.PAYLOAD
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class WidgetApiModel(
    @field:Schema(required = false)
    val screenWidgetUUID: UUID,

    @field:Schema(required = true)
    val widgetCode: DashboardWidgetType,

    @field:Schema(description = PAYLOAD, required = false)
    val widgetPayload: JsonNode? = null,
)