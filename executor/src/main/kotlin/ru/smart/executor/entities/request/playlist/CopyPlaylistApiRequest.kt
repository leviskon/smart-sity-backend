package ru.smart.executor.entities.request.playlist

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class CopyPlaylistApiRequest(

    @Schema(description = "Playlist UUID. Size(max = 64)", required = true)
    @field:NotBlank
    @field:Size(max = 64)
    val playlistUUID: String,

)