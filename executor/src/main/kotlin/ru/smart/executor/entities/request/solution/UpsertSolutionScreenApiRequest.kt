package ru.smart.executor.entities.request.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.JsonNode
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.common.api.entities.ApiModelConstants.UUID_OR_NULL_REGEX
import javax.validation.Valid
import javax.validation.constraints.Max
import javax.validation.constraints.Min
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Pattern
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class UpsertSolutionScreenApiRequest(
    @field:Size(max = 255)
    @field:Schema(required = false)
    @field:Pattern(regexp = UUID_OR_NULL_REGEX)
    val screenUUID: String? = null,

    @field:NotBlank
    @field:Size(max = ApiModelConstants.Screen.NAME_MAX_LENGTH)
    @field:Schema(required = true)
    val screenName: String = "",

    @field:NotNull
    @field:Min(ApiModelConstants.Screen.POSITION_X_MIN)
    @field:Max(ApiModelConstants.Screen.POSITION_X_MAX)
    @field:Schema(description = ApiModelConstants.Screen.Description.POSITION_X, required = true)
    val screenX: Int = 0,

    @field:NotNull
    @field:Min(ApiModelConstants.Screen.POSITION_Y_MIN)
    @field:Max(ApiModelConstants.Screen.POSITION_Y_MAX)
    @field:Schema(description = ApiModelConstants.Screen.Description.POSITION_Y, required = true)
    val screenY: Int = 0,

    @field:NotNull
    @field:Min(ApiModelConstants.Solution.WIDTH_MIN)
    @field:Max(ApiModelConstants.Solution.WIDTH_MAX)
    @field:Schema(description = ApiModelConstants.Screen.Description.WIDTH, required = true)
    val screenWidth: Int = 0,

    @field:NotNull
    @field:Min(ApiModelConstants.Solution.HEIGHT_MIN)
    @field:Max(ApiModelConstants.Solution.HEIGHT_MAX)
    @field:Schema(description = ApiModelConstants.Screen.Description.HEIGHT, required = true)
    val screenHeight: Int = 0,

    @field:Schema(description = ApiModelConstants.Screen.Description.PLAYLIST, required = false)
    val playlistUUID: String? = null,

    @field:Schema(description = ApiModelConstants.PAYLOAD, required = false)
    val screenPayload: JsonNode? = null,

    @field:Valid
    @field:Schema(description = ApiModelConstants.Screen.Description.SCREEN_WIDGETS, required = false)
    val screenWidgets: List<UpsertScreenWidgetApiRequest> = emptyList()
)