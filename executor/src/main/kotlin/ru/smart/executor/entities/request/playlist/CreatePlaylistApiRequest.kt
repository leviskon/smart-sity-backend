package ru.smart.executor.entities.request.playlist

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreatePlaylistApiRequest(

    @Schema(description = "Playlist name. Size(max = 255)", required = true)
    @field:NotBlank
    @field:Size(max = 255)
    var playlistName: String,

) {
    init {
        playlistName = playlistName.trim()
    }
}