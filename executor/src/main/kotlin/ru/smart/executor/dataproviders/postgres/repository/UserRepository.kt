package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartUser
import ru.smart.executor.dataproviders.postgres.projections.user.UserPageProjection
import java.util.*

interface UserRepository : CrudRepository<SmartUser, UUID> {

    fun findByUserUUIDAndUserDeletedFalse(userUUID: UUID): Optional<SmartUser>

    @Query("""
        SELECT u.*
        FROM smart_users u
        WHERE u.user_deleted = false
        AND u.group_name != 'DASHBOARD'
        AND (u.user_uuid <> :userUUID
            AND ((:userEmail IS NOT NULL AND LOWER(u.user_email) = LOWER(CAST(:userEmail AS VARCHAR))) 
                OR (:userPhone IS NOT NULL AND u.user_phone = CAST(:userPhone AS VARCHAR))))
        LIMIT 1
    """, nativeQuery = true)
    fun findFirstByUUIDNotAndEmailOrPhone(userUUID: UUID, userEmail: String?, userPhone: String?) : Optional<SmartUser>

    @Query("""
        SELECT s.*
        FROM smart_users s
        WHERE s.user_deleted = false 
        AND LOWER(s.user_email) = LOWER(:userEmail) 
        AND s.group_name != 'DASHBOARD'
        LIMIT 1
    """,
        nativeQuery = true
    )
    fun findByUserEmailAndUserDeletedFalse(userEmail: String): Optional<SmartUser>
    fun findByUserPhoneAndUserDeletedFalse(userPhone: String): Optional<SmartUser>

    @Query("""
        SELECT u.*
        FROM smart_users u
        WHERE (LOWER(u.user_name) = LOWER(CAST(:userName AS VARCHAR))
            OR (u.user_deleted = false AND LOWER(u.user_email) = LOWER(CAST(:userEmail AS VARCHAR)))
            OR (u.user_deleted = false AND u.user_phone IS NOT NULL AND u.user_phone = CAST(:userPhone AS VARCHAR)))
            AND u.group_name != 'DASHBOARD'
        LIMIT 1
    """, nativeQuery = true)
    fun findUniqueUser(
        userName: String,
        userEmail: String,
        userPhone: String?
    ) : Optional<SmartUser>

    fun findByUserNameAndUserDeletedFalse(userName: String): Optional<SmartUser>

    @Query("""
        SELECT 
            u.userUUID AS userUUID,
            u.userName AS userName,
            u.userAvatarUUID AS userAvatarUUID,
            u.userPhone AS userPhone,
            u.userEmail AS userEmail,
            u.groupName AS groupName,
            u.fullName AS fullName,
            u.userBlocked AS userBlocked,
            u.commentOnChange AS commentOnChange,
            u.userPayload AS userPayload,
            u.clientUUID AS clientUUID,
            c.clientName AS clientName,
            c.clientDescription AS clientDescription,
            c.isPartner AS partner,
            u.createdBy AS createdBy,
            u.updatedBy AS updatedBy,
            u.created AS created,
            u.updated AS updated
        FROM SmartUser u
        LEFT JOIN SmartClient c ON u.clientUUID = c.clientUUID
        WHERE u.userDeleted = false
            AND (coalesce(:search, null) IS NULL OR lower(u.userEmail) LIKE %:search%)
            AND (coalesce(:clientUUID, null) IS NULL OR u.clientUUID = :clientUUID)
            AND (coalesce(:groupName, null) IS NULL OR u.groupName = :groupName)
            AND u.groupName IN  ('USER', 'ADMIN', 'CLIENT')
    """, countQuery = """
        SELECT count(u)
        FROM SmartUser u
        WHERE u.userDeleted = false
            AND (coalesce(:search, null) IS NULL OR lower(u.userEmail) LIKE %:search%)
            AND (coalesce(:clientUUID, null) IS NULL OR u.clientUUID = :clientUUID)
            AND (coalesce(:groupName, null) IS NULL OR u.groupName = :groupName)
            AND u.groupName IN  ('USER', 'ADMIN', 'CLIENT')
    """)
    fun findUsersPage(
        search: String?,
        clientUUID: UUID?,
        groupName: UserGroupEnum?,
        pageable: Pageable
    ) : Page<UserPageProjection>

    fun findAllByUserUUIDInAndUserDeletedFalse(userUUIDs: Set<UUID>) : List<SmartUser>

    @Query("""
        SELECT u.*
        FROM smart_users u
        WHERE u.user_deleted = false
        AND LOWER(u.user_email) = LOWER(CAST(:userEmail AS varchar))
        AND u.group_name != 'DASHBOARD'
        LIMIT 1
    """, nativeQuery = true)
    fun findUniqueUserEmailAndDeletedFalse(userEmail: String) : Optional<SmartUser>
}