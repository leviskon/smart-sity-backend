package ru.smart.executor.entities.response.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.JsonNode
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class ScreenApiModel(
    @field:Schema(required = false)
    val screenUUID: UUID,

    @field:Schema(required = true)
    val screenName: String,

    @field:Schema(description = ApiModelConstants.Screen.Description.POSITION_X, required = true)
    val screenX: Int,

    @field:Schema(description = ApiModelConstants.Screen.Description.POSITION_Y, required = true)
    val screenY: Int,

    @field:Schema(description = ApiModelConstants.Screen.Description.WIDTH, required = true)
    val screenWidth: Int,

    @field:Schema(description = ApiModelConstants.Screen.Description.HEIGHT, required = true)
    val screenHeight: Int,

    @field:Schema(description = ApiModelConstants.Screen.Description.PLAYLIST, required = false)
    val playlistUUID: UUID?,

    @field:Schema(description = ApiModelConstants.PAYLOAD, required = false)
    val screenPayload: JsonNode? = null,

    @field:Schema(description = ApiModelConstants.Screen.Description.SCREEN_WIDGETS, required = true)
    val screenWidgets: List<WidgetApiModel> = emptyList(),

    @field:Schema(description = ApiModelConstants.DATE_TIME_ISO_DESC, example = ApiModelConstants.DATE_TIME_ISO_EXAMPLE)
    val created: String,

    @field:Schema(description = ApiModelConstants.DATE_TIME_ISO_DESC, example = ApiModelConstants.DATE_TIME_ISO_EXAMPLE)
    val updated: String
)