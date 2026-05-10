package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.executor.dataproviders.postgres.entities.SmartDashboardPlaylist
import ru.smart.executor.domain.dashboard.projections.DashboardPlaylistPageProjection
import java.util.Optional
import java.util.UUID

interface DashboardPlaylistRepository : CrudRepository<SmartDashboardPlaylist, UUID> {

    @Query("""
        SELECT dp
        FROM SmartDashboardPlaylist dp 
        WHERE dp.dashboardPlaylistDeleted = false 
        AND dp.isActive = true
        AND dp.dashboardUUID = :dashboardUUID
    """)
    fun findActiveByDashboardUUIDAndNotDeleted(
        dashboardUUID: UUID
    ) : Optional<SmartDashboardPlaylist>

    fun findByDashboardPlaylistUUIDAndDashboardPlaylistDeletedFalse(
        dashboardPlaylistUUID: UUID
    ) : Optional<SmartDashboardPlaylist>

    fun findAllByDashboardPlaylistUUIDInAndDashboardPlaylistDeletedFalse(
        dashboardPlaylistUUID: Set<UUID>
    ) : List<SmartDashboardPlaylist>

    @Query("""
        SELECT p.playlistName
        FROM SmartDashboardPlaylist dp
        LEFT JOIN SmartPlaylist p ON dp.playlistUUID = p.playlistUUID
        WHERE dp.dashboardPlaylistDeleted = false 
        AND p.playlistDeleted = false
        AND dp.dashboardUUID = :dashboardUUID
        AND dp.playlistUUID IN :playlistUUIDs
    """)
    fun findActivePlaylistNamesByDashboardUUID(dashboardUUID: UUID, playlistUUIDs: Set<UUID>) : Set<String>

    @Query("""
        SELECT 
            dp.dashboardPlaylistUUID AS dashboardPlaylistUUID,
            p.playlistName AS playlistName,
            MAX(CAST(c.coverUUID AS string)) AS playlistCoverUUID,
            SUM(c.contentDuration) AS playlistDuration,
            dp.isActive AS playlistActive,
            COALESCE(MAX(pc.updated), p.updated) AS playlistUpdate
        FROM SmartDashboardPlaylist dp
        LEFT JOIN SmartPlaylist p ON dp.playlistUUID = p.playlistUUID AND p.playlistDeleted = false 
        LEFT JOIN SmartDashboard d ON dp.dashboardUUID = d.dashboardUUID AND d.dashboardDeleted = false 
        LEFT JOIN SmartPlaylistContent pc ON dp.playlistUUID = pc.playlistUUID AND pc.playlistContentDeleted = false 
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID AND c.contentDeleted = false 
        WHERE d.dashboardUUID = :dashboardUUID 
        AND dp.dashboardPlaylistDeleted = false
        AND p.playlistDeleted = false 
        GROUP BY dp.dashboardPlaylistUUID, p.playlistName, p.updated, dp.isActive
    """, countQuery = """
        SELECT COUNT(DISTINCT(dp.dashboardPlaylistUUID))
        FROM SmartDashboardPlaylist dp
        LEFT JOIN SmartPlaylist p ON dp.playlistUUID = p.playlistUUID AND p.playlistDeleted = false 
        LEFT JOIN SmartDashboard d ON dp.dashboardUUID = d.dashboardUUID AND d.dashboardDeleted = false 
        WHERE d.dashboardUUID = :dashboardUUID
        AND dp.dashboardPlaylistDeleted = false
        AND p.playlistDeleted = false
    """)
    fun findDashboardPlaylistPage(
        dashboardUUID: UUID,
        pageable: Pageable
    ) : Page<DashboardPlaylistPageProjection>

}