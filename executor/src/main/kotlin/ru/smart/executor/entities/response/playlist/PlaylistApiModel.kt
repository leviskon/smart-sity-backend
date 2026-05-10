package ru.smart.executor.entities.response.playlist

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class PlaylistApiModel(
    @Schema(description = "Playlist UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val playlistUUID: UUID,

    @Schema(description = "Playlist name", required = true)
    val playlistName: String,

)