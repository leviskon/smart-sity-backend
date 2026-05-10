package ru.smart.executor.entities.request.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.JsonNode
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.Max
import javax.validation.constraints.Min
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateSolutionApiRequest(
    @field:NotBlank
    @field:Schema(required = true)
    @field:Size(max = ApiModelConstants.Solution.CODE_MAX_LENGTH)
    val solutionCode: String = "",

    @field:NotBlank
    @field:Size(max = ApiModelConstants.Solution.NAME_MAX_LENGTH)
    @field:Schema(required = true)
    val solutionName: String = "",

    @field:NotNull
    @field:Min(ApiModelConstants.Solution.WIDTH_MIN)
    @field:Max(ApiModelConstants.Solution.WIDTH_MAX)
    @field:Schema(description = ApiModelConstants.Solution.Description.WIDTH, required = true)
    val solutionWidth: Int = 0,

    @field:NotNull
    @field:Min(ApiModelConstants.Solution.HEIGHT_MIN)
    @field:Max(ApiModelConstants.Solution.HEIGHT_MAX)
    @field:Schema(description = ApiModelConstants.Solution.Description.HEIGHT, required = true)
    val solutionHeight: Int = 0,

    @field:Schema(description = ApiModelConstants.PAYLOAD, required = false)
    val solutionPayload: JsonNode? = null,
)