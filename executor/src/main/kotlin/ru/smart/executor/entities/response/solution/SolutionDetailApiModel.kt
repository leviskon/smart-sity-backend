package ru.smart.executor.entities.response.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.JsonNode
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.common.api.entities.ApiModelConstants.DATE_TIME_ISO_DESC
import ru.smart.common.api.entities.ApiModelConstants.DATE_TIME_ISO_EXAMPLE
import ru.smart.common.api.entities.ApiModelConstants.PAYLOAD
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class SolutionDetailApiModel(
    @field:Schema(required = true)
    val solutionUUID: UUID,

    @field:Schema(required = true)
    val solutionCode: String,

    @field:Schema(required = true)
    val solutionName: String,

    @field:Schema(description = ApiModelConstants.Solution.Description.WIDTH, required = true)
    val solutionWidth: Int,

    @field:Schema(description = ApiModelConstants.Solution.Description.HEIGHT, required = true)
    val solutionHeight: Int,

    @field:Schema(description = PAYLOAD, required = true)
    val solutionPayload: JsonNode? = null,

    @field:Schema(description = ApiModelConstants.Solution.Description.PUBLISHED, required = true)
    val solutionPublished: Boolean,

    @field:Schema(required = true)
    val solutionScreens: List<ScreenApiModel> = emptyList(),

    @field:Schema(description = DATE_TIME_ISO_DESC, example = DATE_TIME_ISO_EXAMPLE)
    val created: String,

    @field:Schema(description = DATE_TIME_ISO_DESC, example = DATE_TIME_ISO_EXAMPLE)
    val updated: String
)