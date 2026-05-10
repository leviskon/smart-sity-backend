package ru.smart.executor.entities.request.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.JsonNode
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.common.api.entities.ApiModelConstants.PAYLOAD
import ru.smart.common.api.entities.ApiModelConstants.UUID_OR_NULL_REGEX
import javax.validation.constraints.Pattern

@JsonIgnoreProperties(ignoreUnknown = true)
data class UpsertScreenWidgetApiRequest(
    @field:Schema(required = false)
    @field:Pattern(regexp = UUID_OR_NULL_REGEX)
    val screenWidgetUUID: String? = null,

    @field:Schema(required = true)
    val widgetCode: DashboardWidgetType,

    @field:Schema(description = PAYLOAD, required = false)
    val widgetPayload: JsonNode? = null,
)