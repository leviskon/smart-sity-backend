package ru.smart.executor.entities.request.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.JsonNode
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.common.entities.SolutionBlockTypeEnum
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class SolutionBlockApiModel(
    @Schema(required = true)
    val uuid: UUID,

    @Schema(description = ApiModelConstants.Solution.Description.BLOCK_TYPE, required = true)
    val type: SolutionBlockTypeEnum,

    @Schema(description = ApiModelConstants.Solution.Description.BLOCK_NAME, required = false)
    val name: String? = null,

    @Schema(description = ApiModelConstants.Solution.Description.BLOCK_CODE, required = false)
    val code: String? = null,

    @Schema(description = ApiModelConstants.Solution.Description.BLOCK_POSITION_X, required = false)
    val positionX: Int? = null,

    @Schema(description = ApiModelConstants.Solution.Description.BLOCK_POSITION_Y, required = false)
    val positionY: Int? = null,

    @Schema(description = ApiModelConstants.Solution.Description.BLOCK_WIDTH, required = false)
    val width: Int? = null,

    @Schema(description = ApiModelConstants.Solution.Description.BLOCK_HEIGHT, required = false)
    val height: Int? = null,

    @Schema(description = ApiModelConstants.Solution.Description.BLOCK_PLAYLIST, required = false)
    val playlistUUID: UUID? = null,

    @Schema(description = ApiModelConstants.Solution.Description.BLOCK_PAYLOAD, required = false)
    val payload: JsonNode? = null,

    @Schema(description = ApiModelConstants.Solution.Description.BLOCK_CHILD, required = false)
    val blocks: List<SolutionBlockApiModel>,
)