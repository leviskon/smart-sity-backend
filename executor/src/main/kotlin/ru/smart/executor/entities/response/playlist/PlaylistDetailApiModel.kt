package ru.smart.executor.entities.response.playlist

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema

@JsonIgnoreProperties(ignoreUnknown = true)
data class PlaylistDetailApiModel(

    @Schema(description = "Playlist UUID", required = true)
    val playListUUID: String,

    @Schema(description = "Playlist name", required = true)
    val playlistName: String,

)