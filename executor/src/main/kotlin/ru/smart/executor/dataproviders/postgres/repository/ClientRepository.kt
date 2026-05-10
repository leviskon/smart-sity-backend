package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.executor.dataproviders.postgres.entities.SmartClient
import ru.smart.executor.entities.response.client.ClientApiModel
import java.util.Optional
import java.util.UUID

interface ClientRepository : CrudRepository<SmartClient, UUID> {

    fun findByClientUUIDAndClientDeletedFalse(clientUUID: UUID) : Optional<SmartClient>

    fun existsByClientUUIDAndClientDeletedFalse(clientUUID: UUID) : Boolean

    fun existsByClientNameIgnoreCaseAndClientDeletedFalse(clientName: String) : Boolean

    fun existsByClientNameIgnoreCaseAndClientUUIDNotAndClientDeletedFalse(
        clientName: String,
        clientUUID: UUID,
    ) : Boolean

    @Query(""" 
        SELECT new ru.smart.executor.entities.response.client.ClientApiModel(
            c.clientUUID,
            c.clientName,
            c.clientDescription,
            c.isPartner)
        FROM SmartClient c
        WHERE c.clientDeleted = false
            AND (coalesce(:searchByClientName, null) IS NULL 
                OR lower(c.clientName) LIKE %:searchByClientName%)
    """)
    fun findAllByContentClientName(searchByClientName: String?) : List<ClientApiModel>

}