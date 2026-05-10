package ru.smart.executor.entities.response.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.JsonNode
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class PublishedSolutionDetailApiModel(
    @field:Schema(required = true)
    val solutionUUID: UUID,

    @field:Schema(required = true)
    val solutionName: String,

    @field:Schema(required = true)
    val solutionCode: String,

    @field:Schema(required = true)
    val solutionWidth: Int,

    @field:Schema(required = true)
    val solutionHeight: Int,

    @field:Schema(description = ApiModelConstants.PAYLOAD, required = true)
    val solutionPayload: JsonNode?,

    @field:Schema(required = true)
    val solutionScreens: List<ScreenApiModel>,

    @field:Schema(description = ApiModelConstants.DATE_TIME_ISO_DESC, example = ApiModelConstants.DATE_TIME_ISO_EXAMPLE)
    val created: String,

    @field:Schema(description = ApiModelConstants.DATE_TIME_ISO_DESC, example = ApiModelConstants.DATE_TIME_ISO_EXAMPLE)
    val updated: String,
)