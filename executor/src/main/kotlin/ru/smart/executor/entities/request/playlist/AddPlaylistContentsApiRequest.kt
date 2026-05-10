package ru.smart.executor.entities.request.playlist

import java.util.UUID

data class AddPlaylistContentsApiRequest(
    val contentUUIDs: Set<UUID>,
)