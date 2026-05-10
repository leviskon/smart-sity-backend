package ru.smart.executor.entities.request.dashboard

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import java.util.*

@JsonIgnoreProperties(ignoreUnknown = true)
data class AddDashboardPlaylistsApiRequest(

    @Schema(description = "Playlist UUIDs to add to the dashboard")
    val playlistUUIDs: Set<UUID>

)