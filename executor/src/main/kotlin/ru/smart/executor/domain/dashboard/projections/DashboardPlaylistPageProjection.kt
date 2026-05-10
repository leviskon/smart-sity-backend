package ru.smart.executor.domain.dashboard.projections

import java.sql.Timestamp
import java.util.*

interface DashboardPlaylistPageProjection {
    val dashboardPlaylistUUID: UUID
    val playlistName: String
    val playlistCoverUUID: UUID?
    val playlistDuration: Double?
    val playlistActive: Boolean
    val playlistUpdate: Timestamp
}