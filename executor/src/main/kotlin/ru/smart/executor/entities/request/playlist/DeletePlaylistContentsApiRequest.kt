package ru.smart.executor.entities.request.playlist

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import java.util.*
import javax.validation.constraints.NotNull

@JsonIgnoreProperties(ignoreUnknown = true)
data class DeletePlaylistContentsApiRequest(

    @Schema(description = "Playlist content UUIDs to delete")
    @field:NotNull
    val playlistContentUUIDs: Set<UUID> = emptySet()

)