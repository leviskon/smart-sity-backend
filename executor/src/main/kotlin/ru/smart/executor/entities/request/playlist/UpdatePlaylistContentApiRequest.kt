package ru.smart.executor.entities.request.playlist

import java.util.UUID

data class UpdatePlaylistContentApiRequest(
    val playlistContentUUID: UUID,
    val playlistContentRepeat: Int,
)