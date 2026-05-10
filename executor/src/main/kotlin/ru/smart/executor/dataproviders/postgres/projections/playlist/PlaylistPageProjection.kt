package ru.smart.executor.dataproviders.postgres.projections.playlist

import java.sql.Timestamp
import java.util.UUID

interface PlaylistPageProjection {
    val playListUUID: UUID
    val playlistName: String
    val playlistCoverUUID: UUID?
    val playlistContentCount: Int
    val playlistDuration: Double?
    val playlistSize: Long?
    val playlistActive: Boolean
    val playlistUpdated: Timestamp
}