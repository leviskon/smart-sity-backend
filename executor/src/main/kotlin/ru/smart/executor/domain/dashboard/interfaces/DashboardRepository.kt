package ru.smart.executor.domain.dashboard.interfaces

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import ru.smart.executor.dataproviders.postgres.projections.DashboardWithActivePlaylistUUIDProjection
import ru.smart.executor.domain.dashboard.projections.DashboardCountsProjection
import ru.smart.executor.domain.dashboard.projections.DashboardPageProjection
import ru.smart.executor.domain.dashboard.projections.DashboardWithoutWidgetPageProjection
import java.sql.Timestamp
import java.util.Optional
import java.util.UUID

interface DashboardRepository : CrudRepository<SmartDashboard, UUID>, JpaSpecificationExecutor<SmartDashboard> {

    fun findDashboardsByDashboardDeletedFalse(): List<SmartDashboard>

    fun findByDashboardUUIDAndDashboardDeletedFalse(dashboardUUID: UUID) : Optional<SmartDashboard>

    fun existsByDashboardUUIDAndDashboardDeletedFalse(dashboardUUID: UUID) : Boolean

    fun findAllByDashboardUUIDInAndDashboardDeletedFalse(dashboardUUIDs: Set<UUID>) : List<SmartDashboard>

    fun findByDashboardCodeAndDashboardDeletedFalse(dashboardCode: String) : Optional<SmartDashboard>

    @Query("""
        SELECT
            d.dashboardUUID AS dashboardUUID,
            d.userUUID AS userUUID,
            d.dashboardName AS dashboardName,
            d.dashboardType AS dashboardType,
            d.dashboardWidth AS dashboardWidth,
            d.dashboardHeight AS dashboardHeight,
            d.dashboardPayload AS dashboardPayload,
            CASE WHEN l.logEventType IS NULL OR l.logEventType = 'ERROR' THEN false ELSE true END AS dashboardIsOnline,
            d.dashboardCode AS dashboardCode,
            d.created AS created,
            d.updated AS updated,
            d.scheduleUUID AS scheduleUUID,
            s.scheduleName AS scheduleName
        FROM SmartDashboard d
        LEFT JOIN SmartDashboardLog l ON l.dashboardUUID = d.dashboardUUID
           AND l.logCreated = (
                SELECT MAX(sl.logCreated)
                FROM SmartDashboardLog sl
                WHERE sl.dashboardUUID = d.dashboardUUID
           )
        LEFT JOIN SmartSchedule s ON s.scheduleUUID = d.scheduleUUID
        WHERE d.dashboardDeleted = false AND d.dashboardUUID = :dashboardUUID
    """)
    fun findDashboard(dashboardUUID: UUID) : Optional<DashboardPageProjection>

    @Deprecated("Not needed anymore")
    @Query("""
        SELECT 
            d.dashboardName AS dashboardName,
            d.dashboardType AS dashboardType,
            dp.playlistUUID AS playlistUUID
        FROM SmartDashboard d
        LEFT JOIN SmartDashboardPlaylist dp 
            ON d.dashboardUUID = dp.dashboardUUID 
                AND dp.dashboardPlaylistDeleted = false
                AND dp.isActive = true
        WHERE d.dashboardUUID = :dashboardUUID AND d.dashboardDeleted = false
    """)
    fun findDashboardWithActivePlaylistUUID(
        dashboardUUID: UUID
    ) : Optional<DashboardWithActivePlaylistUUIDProjection>

    @Query("""
          SELECT
            d.dashboardUUID AS dashboardUUID,
            d.userUUID AS userUUID,
            d.dashboardName AS dashboardName,
            d.dashboardType AS dashboardType,
            d.dashboardPayload AS dashboardPayload,
            CASE WHEN l.logEventType IS NULL OR l.logEventType = 'ERROR' THEN false ELSE true END AS dashboardIsOnline,
            d.dashboardCode AS dashboardCode,
            d.dashboardWidth AS dashboardWidth,
            d.dashboardHeight AS dashboardHeight,
            d.created AS created,
            d.updated AS updated,
            d.scheduleUUID AS scheduleUUID,
            s.scheduleName AS scheduleName
        FROM SmartDashboard d
        LEFT JOIN SmartDashboardLog l ON l.dashboardUUID = d.dashboardUUID 
            AND l.logCreated = (SELECT MAX(logCreated)
                            FROM SmartDashboardLog
                            WHERE dashboardUUID = l.dashboardUUID
                            AND (coalesce(:startDate, null) IS NULL OR logCreated >= :startDate)
                            AND (coalesce(:endDate, null) IS NULL OR logCreated <= :endDate))
        LEFT JOIN SmartUser u ON u.userUUID = d.dashboardUserUUID
        LEFT JOIN SmartSchedule s ON s.scheduleUUID = d.scheduleUUID
        WHERE d.dashboardDeleted = false
        AND (COALESCE(:clientUUID, null) IS NULL 
                OR (u.clientUUID IS NOT NULL AND u.clientUUID = :clientUUID))
        AND (coalesce(:search, null) IS NULL 
            OR lower(d.dashboardName) LIKE %:search%
            OR lower(d.dashboardCode) LIKE %:search%)
        AND (coalesce(:dashboardType, null) IS NULL OR d.dashboardType = :dashboardType)
        AND (coalesce(:minWidth, null) IS NULL OR d.dashboardWidth >= :minWidth)
        AND (coalesce(:maxWidth, null) IS NULL OR d.dashboardWidth <= :maxWidth)
        AND (coalesce(:minHeight, null) IS NULL OR d.dashboardHeight >= :minHeight)
        AND (coalesce(:maxHeight, null) IS NULL OR d.dashboardHeight <= :maxHeight)
        AND (coalesce(:status, null) IS NULL 
            OR (:status = true AND l.logEventType IS NOT NULL AND l.logEventType <> 'ERROR')
            OR (:status = false AND (l.logEventType IS NULL OR l.logEventType = 'ERROR')))
        AND (coalesce(:startDate, null) IS NULL OR d.created >= :startDate)
        AND (coalesce(:endDate, null) IS NULL OR d.created <= :endDate)
    """, countQuery = """
        SELECT
            COUNT(d)
        FROM SmartDashboard d
        LEFT JOIN SmartDashboardLog l ON d.dashboardUUID = l.dashboardUUID 
            AND l.logCreated = (SELECT MAX(logCreated)
                            FROM SmartDashboardLog
                            WHERE dashboardUUID = l.dashboardUUID
                            AND (coalesce(:startDate, null) IS NULL OR logCreated >= :startDate)
                            AND (coalesce(:endDate, null) IS NULL OR logCreated <= :endDate))
        LEFT JOIN SmartUser u ON d.dashboardUserUUID = u.userUUID
        LEFT JOIN SmartSchedule s ON s.scheduleUUID = d.scheduleUUID
        WHERE d.dashboardDeleted = false
        AND (COALESCE(:clientUUID, null) IS NULL 
                OR (u.clientUUID IS NOT NULL AND u.clientUUID = :clientUUID))
        AND (coalesce(:search, null) IS NULL 
            OR lower(d.dashboardName) LIKE %:search%
            OR lower(d.dashboardCode) LIKE %:search%)
        AND (coalesce(:dashboardType, null) IS NULL OR d.dashboardType = :dashboardType)
        AND (coalesce(:minWidth, null) IS NULL OR d.dashboardWidth >= :minWidth)
        AND (coalesce(:maxWidth, null) IS NULL OR d.dashboardWidth <= :maxWidth)
        AND (coalesce(:minHeight, null) IS NULL OR d.dashboardHeight >= :minHeight)
        AND (coalesce(:maxHeight, null) IS NULL OR d.dashboardHeight <= :maxHeight)
        AND (coalesce(:status, null) IS NULL 
            OR (:status = true AND l.logEventType IS NOT NULL AND l.logEventType <> 'ERROR')
            OR (:status = false AND (l.logEventType IS NULL OR l.logEventType = 'ERROR')))
        AND (coalesce(:startDate, null) IS NULL OR d.created >= :startDate)
        AND (coalesce(:endDate, null) IS NULL OR d.created <= :endDate)
    """)
    fun  findDashboardPage(
        clientUUID: UUID?,
        search: String?,
        dashboardType: DashboardTypeEnum? = null,
        status: Boolean?,
        startDate: Timestamp? = null,
        endDate: Timestamp? = null,
        minWidth: Int? = null,
        maxWidth: Int? = null,
        minHeight: Int? = null,
        maxHeight: Int? = null,
        pageable: Pageable
    ) : Page<DashboardPageProjection>

    @Query(value = """
        SELECT
            d.dashboardUUID AS dashboardUUID,
            d.dashboardName AS dashboardName,
            d.dashboardType AS dashboardType,
            d.dashboardPayload AS dashboardPayload,
            CASE WHEN l.logEventType IS NULL OR l.logEventType = 'ERROR' THEN false ELSE true END AS dashboardIsOnline,
            d.dashboardCode AS dashboardCode,
            d.created AS created,
            d.updated AS updated
        FROM SmartDashboard d
        LEFT JOIN SmartDashboardLog l ON d.dashboardUUID = l.dashboardUUID 
            AND l.logCreated = (SELECT MAX(logCreated)
                            FROM SmartDashboardLog
                            WHERE dashboardUUID = l.dashboardUUID
                            AND (coalesce(:startDate, null) IS NULL OR logCreated >= :startDate)
                            AND (coalesce(:endDate, null) IS NULL OR logCreated <= :endDate))
        LEFT JOIN SmartUser u ON d.dashboardUserUUID = u.userUUID
        WHERE d.dashboardDeleted = false
        AND (coalesce(:clientUUID, null) IS NULL 
            OR (u.clientUUID IS NOT NULL AND u.clientUUID = :clientUUID))
        AND (coalesce(:search, null) IS NULL 
            OR lower(d.dashboardName) LIKE %:search%
            OR lower(d.dashboardCode) LIKE %:search%)
        AND (d.dashboardType IN :azsTypes)
        AND (coalesce(:status, null) IS NULL 
            OR (:status = true AND l.logEventType IS NOT NULL AND l.logEventType <> 'ERROR')
            OR (:status = false AND (l.logEventType IS NULL OR l.logEventType = 'ERROR')))
        AND (coalesce(:startDate, null) IS NULL OR d.created >= :startDate)
        AND (coalesce(:endDate, null) IS NULL OR d.created <= :endDate)
    """, countQuery = """
        SELECT
            COUNT(d)
        FROM SmartDashboard d
        LEFT JOIN SmartDashboardLog l ON d.dashboardUUID = l.dashboardUUID 
            AND l.logCreated = (SELECT MAX(logCreated)
                                FROM SmartDashboardLog
                                WHERE dashboardUUID = l.dashboardUUID
                                AND (coalesce(:startDate, null) IS NULL OR logCreated >= :startDate)
                                AND (coalesce(:endDate, null) IS NULL OR logCreated <= :endDate))
        LEFT JOIN SmartUser u ON d.dashboardUserUUID = u.userUUID
        WHERE d.dashboardDeleted = false
        AND (coalesce(:clientUUID, null) IS NULL 
            OR (u.clientUUID IS NOT NULL AND u.clientUUID = :clientUUID))
        AND (coalesce(:search, null) IS NULL 
            OR lower(d.dashboardName) LIKE %:search%
            OR lower(d.dashboardCode) LIKE %:search%)
        AND (d.dashboardType IN :azsTypes)
        AND (coalesce(:status, null) IS NULL 
            OR (:status = true AND l.logEventType IS NOT NULL AND l.logEventType <> 'ERROR')
            OR (:status = false AND (l.logEventType IS NULL OR l.logEventType = 'ERROR')))
        AND (coalesce(:startDate, null) IS NULL OR d.created >= :startDate)
        AND (coalesce(:endDate, null) IS NULL OR d.created <= :endDate)
    """)
    fun findDashboardAzsPage(
        azsTypes: Set<DashboardTypeEnum>,
        clientUUID: UUID? = null,
        search: String?,
        status: Boolean?,
        startDate: Timestamp?,
        endDate: Timestamp?,
        pageable: Pageable,
    ) : Page<DashboardPageProjection>

    @Query("""
        SELECT 
            SUM(CASE WHEN l.logCreated IS NOT NULL
                AND l.logEventType <> 'ERROR' THEN 1 ELSE 0 END) AS dashboardActiveCount,
            SUM(CASE WHEN l.logCreated IS NULL
                OR l.logEventType = 'ERROR' THEN 1 ELSE 0 END) AS dashboardWarnCount
        FROM SmartDashboard d
        LEFT JOIN SmartDashboardLog l ON l.dashboardUUID = d.dashboardUUID
        AND l.logCreated = (SELECT MAX(logCreated)
                            FROM SmartDashboardLog
                            WHERE dashboardUUID = l.dashboardUUID)
        WHERE d.dashboardDeleted = false
    """)
    fun findDashboardCounter() : Optional<DashboardCountsProjection>

    @Query(value =  """
         SELECT 
            d.dashboardUUID AS dashboardUUID,
            d.userUUID as userUUID,
            d.dashboardName AS dashboardName,
            d.dashboardType AS dashboardType,
            d.dashboardPayload AS dashboardPayload,
            d.dashboardCode AS dashboardCode
        FROM SmartDashboard d
        WHERE d.dashboardDeleted = false 
        AND d.dashboardUUID NOT IN (
            SELECT w.dashboardUUID 
            FROM SmartWidget w 
            WHERE w.widgetType = :widgetType)
        AND (coalesce(:search, null) IS NULL 
            OR lower(d.dashboardName) LIKE %:search%
            OR lower(d.dashboardCode) LIKE %:search%) 
    """, countQuery = """
        SELECT COUNT(d) 
        FROM SmartDashboard d
        WHERE d.dashboardDeleted = false 
        AND d.dashboardUUID NOT IN (
            SELECT w.dashboardUUID 
            FROM SmartWidget w 
            WHERE w.widgetType = :widgetType)
        AND (coalesce(:search, null) IS NULL 
            OR lower(d.dashboardName) LIKE %:search%
            OR lower(d.dashboardCode) LIKE %:search%) 
    """)
    fun findActiveDashboardsWithoutWidgetPage(
        widgetType: DashboardWidgetType,
        search: String?,
        pageable: Pageable
    ) : Page<DashboardWithoutWidgetPageProjection>

    @Query("""
        SELECT CASE WHEN COUNT(d) > 0 THEN TRUE ELSE FALSE END
        FROM SmartUser u
        LEFT JOIN SmartDashboard d ON d.dashboardUserUUID = u.userUUID
        WHERE u.clientUUID = (SELECT currentUser.clientUUID from SmartUser currentUser WHERE currentUser.userUUID = :userUUID)
        AND d.dashboardType IN :dashboardAzsTypes
    """)
    fun hasUserDashboardsByDashboardTypes(userUUID: UUID, dashboardAzsTypes: Set<DashboardTypeEnum>) : Boolean

    @Query("""
        SELECT CASE WHEN COUNT(d) > 0 THEN TRUE ELSE FALSE END 
        FROM SmartDashboard d
        LEFT JOIN SmartUser u ON d.dashboardUserUUID = u.userUUID
        WHERE d.dashboardDeleted = false 
        AND u.userBlocked = false
        AND u.userDeleted = false 
        AND d.dashboardUUID = :dashboardUUID
        AND u.clientUUID IS NOT NULL
        AND COALESCE(:clientUUID, NULL) IS NOT NULL 
        AND u.clientUUID = :clientUUID
    """)
    fun isUserDashboard(dashboardUUID: UUID, clientUUID: UUID?) : Boolean

    @Deprecated("Not needed anymore")
    @Query("""
        SELECT 
            CASE 
                WHEN l.logEventType IS NULL OR l.logEventType = 'ERROR' 
                THEN false 
                ELSE true 
            END
        FROM SmartDashboard d
        LEFT JOIN SmartDashboardLog l ON d.dashboardUUID = l.dashboardUUID
            AND l.logCreated = (
                SELECT MAX(logCreated)
                FROM SmartDashboardLog
                WHERE dashboardUUID = :dashboardUUID
            )
        WHERE d.dashboardUUID = :dashboardUUID
    """)
    fun isDashboardOnline(dashboardUUID: UUID): Boolean?

    @Query("""
        SELECT d.dashboardUUID
        from SmartDashboard d
        where d.scheduleUUID = :scheduleUUID
          and d.dashboardDeleted = false
    """)
    fun findDashboardUUIDsBySchedule(scheduleUUID: UUID): List<UUID>
}