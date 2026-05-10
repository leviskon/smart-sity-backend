package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylist
import ru.smart.executor.dataproviders.postgres.projections.playlist.PlaylistPageProjection
import ru.smart.executor.entities.response.playlist.PlaylistApiModel
import java.util.Optional
import java.util.UUID

interface PlaylistRepository : CrudRepository<SmartPlaylist, UUID> {

    fun findAllByPlaylistDeletedFalse() : List<SmartPlaylist>

    fun findByPlaylistUUIDAndPlaylistDeletedFalse(playlistUUID: UUID) : Optional<SmartPlaylist>

    fun existsByPlaylistUUIDAndPlaylistDeletedFalse(playlistUUID: UUID) : Boolean

    fun findAllByPlaylistUUIDIsInAndPlaylistDeletedFalse(playlistUUIDs: Set<UUID>) : List<SmartPlaylist>

    @Query("""
        SELECT new ru.smart.executor.entities.response.playlist.PlaylistApiModel(
            p.playlistUUID,
            p.playlistName)
        FROM SmartPlaylist p
        WHERE p.playlistUUID IN :playlistUUIDs AND p.playlistDeleted = false
    """)
    fun findActivePlaylistApiModels(playlistUUIDs: List<UUID>) : List<PlaylistApiModel>

    @Query("""
        SELECT p
        FROM SmartPlaylist p
        LEFT JOIN SmartPlaylistContent pc ON p.playlistUUID = pc.playlistUUID
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID
        WHERE p.playlistDeleted = false
        AND pc.contentUUID = :dashboardContentUUID
    """)
    fun findAllByDashboardContentUUID(dashboardContentUUID: UUID) : List<SmartPlaylist>

    @Query("""
        SELECT 
            p.playlistUUID AS playListUUID,
            p.playlistName AS playlistName,
            CASE WHEN MAX(CASE WHEN dp.isActive = true AND d.dashboardDeleted = false THEN 1 ELSE 0 END) > 0 THEN true ELSE false END AS playlistActive,
            MAX(CAST(c.coverUUID AS string)) AS playlistCoverUUID,
            COUNT(DISTINCT(c.contentUUID)) AS playlistContentCount,
            (SELECT COALESCE(SUM(c2.contentDuration), 0)
             FROM SmartContent c2
             JOIN SmartPlaylistContent pc2 ON c2.contentUUID = pc2.contentUUID
             WHERE pc2.playlistUUID = p.playlistUUID 
             AND pc2.playlistContentDeleted = false 
             AND c2.contentDeleted = false
            ) AS playlistDuration,
            (SELECT COALESCE(SUM(c4.contentSize), 0)
             FROM SmartContent c4
             JOIN SmartPlaylistContent pc3 ON c4.contentUUID = pc3.contentUUID
             WHERE pc3.playlistUUID = p.playlistUUID 
             AND pc3.playlistContentDeleted = false 
             AND c4.contentDeleted = false
            ) AS playlistSize,
            COALESCE(MAX(pc.updated), p.updated) AS playlistUpdated
        FROM SmartPlaylist p
        LEFT JOIN SmartDashboardPlaylist dp ON p.playlistUUID = dp.playlistUUID AND dp.dashboardPlaylistDeleted = false 
        LEFT JOIN SmartDashboard d ON dp.dashboardUUID = d.dashboardUUID AND d.dashboardDeleted = false
        LEFT JOIN SmartUser u ON d.dashboardUserUUID = u.userUUID AND u.userDeleted = false
        LEFT JOIN SmartPlaylistContent pc ON p.playlistUUID = pc.playlistUUID AND pc.playlistContentDeleted = false 
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID AND c.contentDeleted = false 
        WHERE p.playlistDeleted = false
        AND (COALESCE(:clientUUID, null) IS NULL 
                OR (u.clientUUID IS NOT NULL AND u.clientUUID = :clientUUID))
        AND (COALESCE(:search, null) IS NULL OR LOWER(p.playlistName) LIKE %:search%)
        AND (COALESCE(:dashboardType, null) IS NULL OR d.dashboardType = :dashboardType)
        AND (COALESCE(:dashboardUUID, null) IS NULL OR p.playlistUUID NOT IN (
            SELECT DISTINCT pc.playlistUUID
            FROM SmartPlaylistContent pc
            JOIN SmartDashboardPlaylist dp ON pc.playlistUUID = dp.playlistUUID
            WHERE dp.dashboardUUID = :dashboardUUID 
            AND dp.dashboardPlaylistDeleted = false
        ))
        GROUP BY p.playlistUUID, p.playlistName, p.updated
        HAVING (COALESCE(:playlistActive, null) IS NULL 
            OR (CASE WHEN MAX(CASE WHEN dp.isActive = true AND d.dashboardDeleted = false THEN 1 ELSE 0 END) > 0 THEN true ELSE false END = :playlistActive))
    """, countQuery = """
        SELECT COUNT(p.playlistUUID)
        FROM SmartPlaylist p
        LEFT JOIN SmartDashboardPlaylist dp ON p.playlistUUID = dp.playlistUUID AND dp.dashboardPlaylistDeleted = false 
        LEFT JOIN SmartDashboard d ON dp.dashboardUUID = d.dashboardUUID AND d.dashboardDeleted = false
        LEFT JOIN SmartUser u ON d.dashboardUserUUID = u.userUUID AND u.userDeleted = false
        LEFT JOIN SmartPlaylistContent pc ON p.playlistUUID = pc.playlistUUID AND pc.playlistContentDeleted = false 
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID AND c.contentDeleted = false 
        WHERE p.playlistDeleted = false
        AND (COALESCE(:clientUUID, null) IS NULL 
                OR (u.clientUUID IS NOT NULL AND u.clientUUID = :clientUUID))
        AND (COALESCE(:search, null) IS NULL OR LOWER(p.playlistName) LIKE %:search%)
        AND (COALESCE(:dashboardType, null) IS NULL OR d.dashboardType = :dashboardType)
        AND (COALESCE(:dashboardUUID, null) IS NULL OR p.playlistUUID NOT IN (
            SELECT DISTINCT pc.playlistUUID
            FROM SmartPlaylistContent pc
            JOIN SmartDashboardPlaylist dp ON pc.playlistUUID = dp.playlistUUID
            WHERE dp.dashboardUUID = :dashboardUUID 
            AND dp.dashboardPlaylistDeleted = false
        ))
        GROUP BY p.playlistUUID, p.playlistName, p.updated
        HAVING (COALESCE(:playlistActive, null) IS NULL 
            OR (CASE WHEN MAX(CASE WHEN dp.isActive = true AND d.dashboardDeleted = false THEN 1 ELSE 0 END) > 0 THEN true ELSE false END = :playlistActive))
    """)
    fun  findPlaylistPage(
        dashboardType: DashboardTypeEnum?,
        clientUUID: UUID? = null,
        dashboardUUID: UUID?,
        playlistActive: Boolean?,
        search: String?,
        pageable: Pageable
    ) : Page<PlaylistPageProjection>

    @Query("""
        SELECT 
            p.playlistUUID AS playListUUID,
            p.playlistName AS playlistName,
            CASE WHEN MAX(CASE WHEN dp.isActive = true AND d.dashboardDeleted = false THEN 1 ELSE 0 END) > 0 THEN true ELSE false END AS playlistActive,
            MAX(CAST(c.coverUUID AS string)) AS playlistCoverUUID,
            COUNT(DISTINCT(c.contentUUID)) AS playlistContentCount,
            (SELECT COALESCE(SUM(c2.contentDuration), 0)
             FROM SmartContent c2
             JOIN SmartPlaylistContent pc2 ON c2.contentUUID = pc2.contentUUID
             WHERE pc2.playlistUUID = p.playlistUUID 
             AND pc2.playlistContentDeleted = false 
             AND c2.contentDeleted = false
            ) AS playlistDuration,
            (SELECT COALESCE(SUM(c4.contentSize), 0)
             FROM SmartContent c4
             JOIN SmartPlaylistContent pc3 ON c4.contentUUID = pc3.contentUUID
             WHERE pc3.playlistUUID = p.playlistUUID 
             AND pc3.playlistContentDeleted = false 
             AND c4.contentDeleted = false
            ) AS playlistSize,
            COALESCE(MAX(pc.updated), p.updated) AS playlistUpdated
        FROM SmartPlaylist p
        LEFT JOIN SmartDashboardPlaylist dp ON p.playlistUUID = dp.playlistUUID AND dp.dashboardPlaylistDeleted = false 
        LEFT JOIN SmartDashboard d ON dp.dashboardUUID = d.dashboardUUID AND d.dashboardDeleted = false
        LEFT JOIN SmartPlaylistContent pc ON p.playlistUUID = pc.playlistUUID AND pc.playlistContentDeleted = false 
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID AND c.contentDeleted = false 
        WHERE p.playlistDeleted = false
        AND (COALESCE(:clientUUID, null) IS NULL OR p.clientUUID = :clientUUID)
        AND (COALESCE(:search, null) IS NULL OR LOWER(p.playlistName) LIKE %:search%)
        AND (COALESCE(:dashboardType, null) IS NULL OR d.dashboardType = :dashboardType)
        AND (COALESCE(:dashboardUUID, null) IS NULL OR p.playlistUUID NOT IN (
            SELECT DISTINCT pc.playlistUUID
            FROM SmartPlaylistContent pc
            JOIN SmartDashboardPlaylist dp ON pc.playlistUUID = dp.playlistUUID
            WHERE dp.dashboardUUID = :dashboardUUID 
            AND dp.dashboardPlaylistDeleted = false
        ))
        GROUP BY p.playlistUUID, p.playlistName, p.updated
        HAVING (COALESCE(:playlistActive, null) IS NULL 
            OR (CASE WHEN MAX(CASE WHEN dp.isActive = true AND d.dashboardDeleted = false THEN 1 ELSE 0 END) > 0 THEN true ELSE false END = :playlistActive))
    """, countQuery = """
        SELECT COUNT(p.playlistUUID)
        FROM SmartPlaylist p
        LEFT JOIN SmartDashboardPlaylist dp ON p.playlistUUID = dp.playlistUUID AND dp.dashboardPlaylistDeleted = false 
        LEFT JOIN SmartDashboard d ON dp.dashboardUUID = d.dashboardUUID AND d.dashboardDeleted = false
        LEFT JOIN SmartPlaylistContent pc ON p.playlistUUID = pc.playlistUUID AND pc.playlistContentDeleted = false 
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID AND c.contentDeleted = false 
        WHERE p.playlistDeleted = false
        AND (COALESCE(:clientUUID, null) IS NULL OR p.clientUUID = :clientUUID)
        AND (COALESCE(:search, null) IS NULL OR LOWER(p.playlistName) LIKE %:search%)
        AND (COALESCE(:dashboardType, null) IS NULL OR d.dashboardType = :dashboardType)
        AND (COALESCE(:dashboardUUID, null) IS NULL OR p.playlistUUID NOT IN (
            SELECT DISTINCT pc.playlistUUID
            FROM SmartPlaylistContent pc
            JOIN SmartDashboardPlaylist dp ON pc.playlistUUID = dp.playlistUUID
            WHERE dp.dashboardUUID = :dashboardUUID 
            AND dp.dashboardPlaylistDeleted = false
        ))
        GROUP BY p.playlistUUID, p.playlistName, p.updated
        HAVING (COALESCE(:playlistActive, null) IS NULL 
            OR (CASE WHEN MAX(CASE WHEN dp.isActive = true AND d.dashboardDeleted = false THEN 1 ELSE 0 END) > 0 THEN true ELSE false END = :playlistActive))
    """)
    fun  findClientPlaylistPage(
        dashboardType: DashboardTypeEnum?,
        clientUUID: UUID? = null,
        dashboardUUID: UUID?,
        playlistActive: Boolean?,
        search: String?,
        pageable: Pageable
    ) : Page<PlaylistPageProjection>

    @Query("""
        SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END
        FROM SmartPlaylist p
        WHERE p.playlistDeleted = false
            AND COALESCE(:clientUUID, null) IS NOT NULL
            AND p.clientUUID = :clientUUID
            AND p.playlistUUID = :playlistUUID
    """)
    fun isUserPlaylist(playlistUUID: UUID, clientUUID: UUID?) : Boolean

    @Query("""
        SELECT p
        FROM SmartPlaylist p
        LEFT JOIN SmartDashboardPlaylist dp ON dp.playlistUUID = p.playlistUUID
        WHERE p.playlistDeleted = false
        AND dp.dashboardPlaylistDeleted = false
        AND dp.dashboardUUID = :dashboardUUID
        AND dp.isActive = true
    """)
    fun findActiveDashboardPlaylists(dashboardUUID: UUID) : List<SmartPlaylist>
}