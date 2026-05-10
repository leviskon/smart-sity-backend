package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.executor.dataproviders.postgres.entities.SmartGroup
import ru.smart.executor.entities.response.group.GroupApiModel
import java.util.Optional
import java.util.UUID

interface GroupRepository : CrudRepository<SmartGroup, UUID> {

    fun findByGroupUUIDAndGroupDeletedFalse(groupUUID: UUID) : Optional<SmartGroup>

    fun existsByGroupNameIgnoreCaseAndGroupDeletedFalse(groupName: String) : Boolean

    fun existsByGroupUUIDAndGroupDeletedFalse(groupUUID: UUID) : Boolean

    fun existsByGroupNameIgnoreCaseAndGroupUUIDNotAndGroupDeletedFalse(groupName: String, groupUUID: UUID) : Boolean

    @Query("""
        SELECT new ru.smart.executor.entities.response.group.GroupApiModel(
            g.groupUUID,
            g.groupName,
            g.groupDescription)
        FROM SmartGroup g
        WHERE g.groupDeleted = false 
            AND (coalesce(:searchByGroupName, null) IS NULL 
                OR lower(g.groupName) LIKE %:searchByGroupName%)
    """)
    fun findAllByContentGroupName(searchByGroupName: String?) : List<GroupApiModel>

}