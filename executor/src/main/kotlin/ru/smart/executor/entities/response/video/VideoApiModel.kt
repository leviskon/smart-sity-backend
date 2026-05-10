package ru.smart.executor.entities.response.video

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.FileTypeEnum
import ru.smart.common.api.entities.ApiModelConstants
import java.util.UUID

data class VideoApiModel(

    @Schema(description = "File uuid", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val fileUUID: UUID,

    @Schema(description = "File type", required = true)
    val fileType: FileTypeEnum,

    @Schema(description = "File fullscreen", required = true)
    val fullScreen: Boolean,

)