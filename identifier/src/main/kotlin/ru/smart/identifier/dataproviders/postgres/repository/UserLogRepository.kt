package ru.smart.identifier.dataproviders.postgres.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.common.logger.LogEventTypeEnum
import ru.smart.identifier.dataproviders.postgres.entities.SmartUserLog
import java.sql.Timestamp
import java.util.*

interface UserLogRepository : CrudRepository<SmartUserLog, UUID> {

    @Query("""
        SELECT l
        FROM SmartUserLog l
        LEFT JOIN SmartUser u ON l.logUserUUID = cast(u.userUUID as string)
        WHERE l.logUserUUID = cast(:logUserUUID as string)
        AND u.userDeleted = false
        AND (COALESCE(:logEventType, null) IS null OR l.logEventType = :logEventType)
        AND (coalesce(:search, null) IS NULL OR lower(l.logPayload) LIKE %:search%)
        AND (coalesce(:startDateTime, null) IS NULL OR l.logCreated >= :startDateTime)
        AND (coalesce(:endDateTime, null) IS NULL OR l.logCreated <= :endDateTime)
    """, countQuery = """
        SELECT COUNT(l)
        FROM SmartUserLog l
        LEFT JOIN SmartUser u ON l.logUserUUID = cast(u.userUUID as string)
        WHERE l.logUserUUID = cast(:logUserUUID as string)
        AND u.userDeleted = false
        AND (COALESCE(:logEventType, null) IS null OR l.logEventType = :logEventType)
        AND (coalesce(:search, null) IS NULL OR lower(l.logPayload) LIKE %:search%)
        AND (coalesce(:startDateTime, null) IS NULL OR l.logCreated >= :startDateTime)
        AND (coalesce(:endDateTime, null) IS NULL OR l.logCreated <= :endDateTime)
    """)
    fun findUserLogPage(
        logUserUUID: UUID,
        search: String?,
        logEventType: LogEventTypeEnum?,
        startDateTime: Timestamp?,
        endDateTime: Timestamp?,
        pageable: Pageable
    ) : Page<SmartUserLog>

}