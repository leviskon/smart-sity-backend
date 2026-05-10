package ru.smart.executor.entities.response.playlist

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardContentTypeEnum
import ru.smart.common.entities.FileTypeEnum
import ru.smart.common.api.entities.ApiModelConstants
import java.util.*

@JsonIgnoreProperties(ignoreUnknown = true)
data class PlaylistContentApiModel(

    @Schema(description = "Playlist content UUID")
    val playlistContentUUID: UUID,

    @Schema(description = "Content name")
    val contentName: String,

    @Schema(description = "Cover UUID")
    val coverUUID: UUID,

    @Schema(description = "File type")
    var fileType: FileTypeEnum,

    @Schema(description = "Content repeat in playlist")
    val contentRepeat: Int,

    @Schema(description = "Content is active to show")
    val contentIsActive: Boolean,

    @Schema(description = "Content duration in seconds")
    val contentDuration: Double,

    @Schema(description = "Content width in px")
    val contentWidth: Int,

    @Schema(description = "Content height in px")
    val contentHeight: Int,

    @Schema(description = "Content type")
    val contentType: DashboardContentTypeEnum,

    @Schema(description = "Content size")
    val contentSize: Long,

    @Schema(description = "Content start date", required = false, example = ApiModelConstants.DATE_EXAMPLE)
    val contentStartDateTime: String? = null,

    @Schema(description = "Content end date", required = false, example = ApiModelConstants.DATE_EXAMPLE)
    val contentEndDateTime: String? = null,

)