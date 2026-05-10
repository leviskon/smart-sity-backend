package ru.smart.executor.entities.response.dashboard

import ru.smart.executor.entities.response.video.VideoApiModel
import java.util.UUID

data class DashboardPlaylistApiModel(
    val playlistUUID: UUID,
    val playlistName: String,
    val videos: List<VideoApiModel>
)