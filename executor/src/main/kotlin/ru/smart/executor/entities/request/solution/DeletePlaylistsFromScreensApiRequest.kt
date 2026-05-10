package ru.smart.executor.entities.request.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class DeletePlaylistsFromScreensApiRequest(
    val playlistUUIDs: Set<UUID> = emptySet(),
)