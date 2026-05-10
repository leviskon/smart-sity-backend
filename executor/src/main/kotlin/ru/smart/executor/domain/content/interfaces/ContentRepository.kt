package ru.smart.executor.domain.content.interfaces

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.common.entities.ContentCategoryEnum
import ru.smart.executor.domain.content.entities.SmartContent
import ru.smart.executor.domain.content.projections.DashboardContentCountsProjection
import ru.smart.executor.domain.content.projections.DashboardContentPageProjection
import java.sql.Timestamp
import java.util.*

interface ContentRepository : CrudRepository<SmartContent, UUID> {

    fun findAllByContentDeletedFalse() : List<SmartContent>

    fun findAllByContentUUIDIsInAndContentDeletedFalse(contentUUIDs: Set<UUID>) : List<SmartContent>

    fun findByContentUUIDAndContentDeletedFalse(contentUUID: UUID) : Optional<SmartContent>

    fun findByFileUUIDAndContentDeletedFalse(fileUUID: UUID) : Optional<SmartContent>

    fun existsByFileUUIDOrCoverUUIDAndContentDeletedFalse(fileUUID: UUID, coverUUID: UUID) : Boolean

    @Query("""
        SELECT 
            dc.contentUUID AS contentUUID,
            dc.coverUUID AS coverUUID,
            dc.fileUUID AS fileUUID,
            dc.contentName AS contentName,
            dc.contentCategory AS contentCategory,
            g.groupName AS groupName,
            c.clientName AS clientName,
            dc.contentHeight AS contentHeight,
            dc.contentWidth AS contentWidth,
            dc.contentDuration AS contentDuration,
            dc.contentStartDateTime AS contentStartDateTime,
            dc.contentEndDateTime AS contentEndDateTime,
            dc.created AS created,
            dc.updated AS updated
        FROM SmartContent dc
        LEFT JOIN SmartClient c ON dc.clientUUID = c.clientUUID
        LEFT JOIN SmartGroup g ON dc.groupUUID = g.groupUUID
        WHERE dc.contentDeleted = false
        AND (coalesce(:search, null) IS NULL OR lower(dc.contentName) LIKE %:search%)
        AND (coalesce(:selectedCategories, null) IS NULL OR dc.contentCategory IN :selectedCategories)
        AND (coalesce(:clientUUID, null) IS NULL OR dc.clientUUID = :clientUUID)
        AND (coalesce(:selectedGroups, null) IS NULL OR dc.groupUUID IN :selectedGroups)
        AND (coalesce(:startDate, null) IS NULL OR (dc.contentEndDateTime IS NULL OR dc.contentEndDateTime >= :startDate))
        AND (coalesce(:endDate, null) IS NULL OR (dc.contentStartDateTime IS NULL OR dc.contentStartDateTime <= :endDate))
        AND (coalesce(:playlistUUID, null) IS NULL OR dc.contentUUID NOT IN (
                SELECT subpc.contentUUID 
                FROM SmartPlaylistContent subpc
                LEFT JOIN SmartPlaylist subp ON subpc.playlistUUID = subp.playlistUUID
                LEFT JOIN SmartContent subc ON subpc.contentUUID = subc.contentUUID
                WHERE subpc.playlistContentDeleted = false
                AND subp.playlistDeleted = false 
                AND subc.contentDeleted = false
                AND (coalesce(subpc.playlistUUID, null) IS NOT NULL) AND subpc.playlistUUID = :playlistUUID))
    """, countQuery = """    
        SELECT count(dc)
        FROM SmartContent dc
        LEFT JOIN SmartClient c ON dc.clientUUID = c.clientUUID
        LEFT JOIN SmartGroup g ON dc.groupUUID = g.groupUUID
        WHERE dc.contentDeleted = false
        AND (coalesce(:search, null) IS NULL OR lower(dc.contentName) LIKE %:search%)
        AND (coalesce(:selectedCategories, null) IS NULL OR dc.contentCategory IN :selectedCategories)
        AND (coalesce(:clientUUID, null) IS NULL OR dc.clientUUID = :clientUUID)
        AND (coalesce(:selectedGroups, null) IS NULL OR dc.groupUUID IN :selectedGroups)
        AND (coalesce(:startDate, null) IS NULL OR (dc.contentEndDateTime IS NULL OR dc.contentEndDateTime >= :startDate))
        AND (coalesce(:endDate, null) IS NULL OR (dc.contentStartDateTime IS NULL OR dc.contentStartDateTime <= :endDate))
        AND (coalesce(:playlistUUID, null) IS NULL OR dc.contentUUID NOT IN (
                SELECT subpc.contentUUID 
                FROM SmartPlaylistContent subpc
                LEFT JOIN SmartPlaylist subp ON subpc.playlistUUID = subp.playlistUUID
                LEFT JOIN SmartContent subc ON subpc.contentUUID = subc.contentUUID
                WHERE subpc.playlistContentDeleted = false
                AND subp.playlistDeleted = false 
                AND subc.contentDeleted = false
                AND (coalesce(subpc.playlistUUID, null) IS NOT NULL) AND subpc.playlistUUID = :playlistUUID))
    """)
    fun findContentPage(
        search: String?,
        clientUUID: UUID?,
        playlistUUID: UUID?,
        selectedGroups: Set<UUID>?,
        selectedCategories: Set<ContentCategoryEnum>?,
        startDate: Timestamp?,
        endDate: Timestamp?,
        pageable: Pageable
    ) : Page<DashboardContentPageProjection>

    @Query("""
        SELECT 
            COUNT(DISTINCT(CASE 
                        WHEN (dc.contentEndDateTime IS NULL OR dc.contentEndDateTime >= :presentDate)
                        AND (dc.contentStartDateTime IS NULL OR dc.contentStartDateTime <= :presentDate) 
                        THEN dc.contentUUID
                        ELSE NULL 
                    END)) AS activeCount,
            COUNT(DISTINCT(CASE 
                        WHEN dc.contentEndDateTime <= :presentDatePlusWeek
                        AND dc.contentEndDateTime >= :presentDate 
                        THEN dc.contentUUID
                        ELSE NULL 
                    END)) AS warningCount,
            COUNT(DISTINCT(CASE 
                        WHEN dc.contentStartDateTime <= :presentDatePlusWeek
                        AND dc.contentStartDateTime > :presentDate 
                        THEN dc.contentUUID
                        ELSE NULL 
                    END)) AS waitingCount
        FROM SmartContent dc
        LEFT JOIN SmartPlaylistContent plc ON dc.contentUUID = plc.contentUUID
        LEFT JOIN SmartDashboardPlaylist dp ON plc.playlistUUID = dp.playlistUUID
        WHERE dc.contentDeleted = false
        AND plc.playlistContentDeleted = false 
        AND dp.dashboardPlaylistDeleted = false
        AND dp.isActive = true
    """)
    fun findCountsByPresentDate(
        presentDate: Timestamp,
        presentDatePlusWeek: Timestamp
    ) : Optional<DashboardContentCountsProjection>

    fun existsByContentUUIDAndContentDeletedTrue(contentUUID: UUID) : Boolean

    fun findByContentUUIDAndContentDeletedTrue(contentUUID: UUID) : Optional<SmartContent>
}

