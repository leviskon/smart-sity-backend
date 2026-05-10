package ru.smart.executor.entities.response.content

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.ContentCategoryEnum
import ru.smart.common.entities.DashboardContentTypeEnum
import ru.smart.common.entities.FileTypeEnum
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.response.playlist.PlaylistApiModel
import java.time.LocalDateTime
import java.util.*

@JsonIgnoreProperties(ignoreUnknown = true)
data class ContentWithPlaylistsApiModel(

    @Schema(description = "Dashboard content uuid", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val contentUUID: UUID,

    @Schema(description = "File uuid", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val fileUUID: UUID,

    @Schema(description = "Cover uuid", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val coverUUID: UUID,

    @Schema(description = "File type", required = true)
    val fileType: FileTypeEnum,

    @Schema(description = "View fullscreen", required = true)
    val viewFullscreen: Boolean = false,

    @Schema(description = "Dashboard content name", required = true)
    val contentName: String,

    @Schema(description = "Dashboard content type", required = true)
    val contentType: DashboardContentTypeEnum,

    @Schema(description = "Dashboard content category", required = true)
    val contentCategory: ContentCategoryEnum,

    @Schema(description = "Content group UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    var groupUUID: UUID,

    @Schema(description = "Content client UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    var clientUUID: UUID,

    @Schema(description = "Content start date time", required = false, example = ApiModelConstants.DATE_EXAMPLE)
    @field:JsonFormat(pattern = ApiModelConstants.DATE_FORMAT)
    val contentStartDateTime: LocalDateTime? = null,

    @Schema(description = "Content end date time", required = false, example = ApiModelConstants.DATE_EXAMPLE)
    @field:JsonFormat(pattern = ApiModelConstants.DATE_FORMAT)
    val contentEndDateTime: LocalDateTime? = null,

    @Schema(description = "Content playlists", required = true)
    val playlists: List<PlaylistApiModel> = listOf()

)