package ru.smart.executor.entities.request.dashboard

import java.util.UUID

data class DeleteDashboardPlaylistApiRequest(
    val dashboardPlaylistUUIDs: Set<UUID> = emptySet()
)