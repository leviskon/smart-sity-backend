package ru.smart.executor.entities.response.playlist

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import java.util.*

@JsonIgnoreProperties(ignoreUnknown = true)
data class PlaylistPageApiModel(

    @Schema(description = "Playlist UUID", example = ApiModelConstants.UUID_EXAMPLE)
    val playlistUUID: UUID,

    @Schema(description = "Playlist name")
    val playlistName: String,

    @Schema(description = "Playlist cover UUID")
    val coverUUID: UUID?,

    @Schema(description = "Number of playlist contents")
    val playlistContentCount: Int,

    @Schema(description = "Playlist total duration")
    val playlistDuration: Double,

    @Schema(description = "Playlist total size")
    val playlistSize: Long,

    @Schema(description = "Playlist active or not status")
    val playlistActive: Boolean,

    @Schema(description = "Playlist updated datetime", required = true, example = ApiModelConstants.DATE_TIME_EXAMPLE)
    @field:JsonFormat(pattern = ApiModelConstants.DATE_TIME_FORMAT, timezone = ApiModelConstants.TIMEZONE)
    val updated: String

)