package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.common.entities.DashboardLogEventTypeEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartDashboardLog
import ru.smart.executor.domain.dashboardLog.projections.DashboardLogProjection
import ru.smart.executor.domain.dashboardLog.projections.DashboardLogReportProjection
import java.sql.Timestamp
import java.time.LocalDate
import java.util.UUID

interface DashboardLogRepository : CrudRepository<SmartDashboardLog, UUID> {

    @Query("""
        SELECT 
            l.logEventType AS logEventType,
            l.logPayload AS logPayload,
            l.logContentShowDate AS logContentShowDate,
            l.contentUUID AS contentUUID,
            c.contentName AS contentName,
            l.dashboardUUID AS dashboardUUID,
            l.logCreated AS logCreated
        FROM SmartDashboardLog l 
        LEFT JOIN SmartDashboard d ON l.dashboardUUID = d.dashboardUUID
        LEFT JOIN SmartContent c ON l.contentUUID = c.contentUUID
        WHERE l.dashboardUUID = :dashboardUUID
        AND d.dashboardDeleted = false
        AND l.logCreated >= :startDate
        AND l.logCreated <= :endDate
        AND (COALESCE(:eventType, NULL) IS NULL OR l.logEventType = :eventType)
        AND (COALESCE(:payload, NULL) IS NULL OR LOWER(l.logPayload) LIKE %:payload%)
    """, countQuery = """
        SELECT COUNT(l) 
        FROM SmartDashboardLog l 
        LEFT JOIN SmartDashboard d ON l.dashboardUUID = d.dashboardUUID
        WHERE l.dashboardUUID = :dashboardUUID
        AND d.dashboardDeleted = false
        AND l.logCreated >= :startDate
        AND l.logCreated <= :endDate
        AND (COALESCE(:eventType, NULL) IS NULL OR l.logEventType = :eventType)
        AND (COALESCE(:payload, NULL) IS NULL OR LOWER(l.logPayload) LIKE %:payload%)   
    """)
    fun findDashboardLogPage(
        dashboardUUID: UUID,
        startDate: Timestamp,
        endDate: Timestamp,
        eventType: DashboardLogEventTypeEnum?,
        payload: String?,
        pageable: Pageable
    ): Page<DashboardLogProjection>

    @Query("""
        SELECT l
        FROM SmartDashboardLog l
        WHERE l.logCreated = (
            SELECT MAX(sl.logCreated)
            FROM SmartDashboardLog sl
            WHERE sl.dashboardUUID = l.dashboardUUID
        )
        AND l.logCreated < :thresholdTime
        AND l.logEventType != 'ERROR'
    """)
    fun findLatestNonErrorLogsOlderThan(thresholdTime: Timestamp): List<SmartDashboardLog>

    @Query("""
        SELECT 
            l.dashboardUUID AS dashboardUUID,
            d.dashboardName AS dashboardName,
            l.contentUUID AS contentUUID,
            c.contentName AS contentName,
            COUNT(l) AS logContentShowCounter,
            l.logContentShowDate AS logContentShowDate,
            l.logCreated AS created
        FROM SmartDashboardLog l
        LEFT JOIN SmartDashboard d ON l.dashboardUUID = d.dashboardUUID
        LEFT JOIN SmartContent c ON l.contentUUID = c.contentUUID
        WHERE l.logEventType = 'VIDEO_START'
          AND (:dashboardUUID IS NULL OR CAST(l.dashboardUUID AS string) = :dashboardUUID)
          AND (:contentUUID IS NULL OR CAST(l.contentUUID AS string) = :contentUUID)
          AND (COALESCE(:from, null) IS NULL OR l.logContentShowDate >= :from)
          AND (COALESCE(:to, null) IS NULL OR l.logContentShowDate <= :to)
        GROUP BY c.fileUUID, l.dashboardUUID, d.dashboardName, l.contentUUID, c.contentName, l.logEventType, l.logContentShowDate, l.logCreated
    """, countQuery = """
        SELECT 
             COUNT(l)
        FROM SmartDashboardLog l
        WHERE l.logEventType = 'VIDEO_START'
          AND (:dashboardUUID IS NULL OR CAST(l.dashboardUUID AS string) = :dashboardUUID)
          AND (:contentUUID IS NULL OR CAST(l.contentUUID AS string) = :contentUUID)
          AND (COALESCE(:from, null) IS NULL OR l.logContentShowDate >= :from)
          AND (COALESCE(:to, null) IS NULL OR l.logContentShowDate <= :to)
        GROUP BY l.dashboardUUID, l.contentUUID, l.logEventType, l.logContentShowDate
    """)
    fun findDashboardLogReport(
        dashboardUUID: String?,
        contentUUID: String?,
        from: LocalDate?,
        to: LocalDate?,
        pageable: Pageable,
    ) : Page<DashboardLogReportProjection>
}