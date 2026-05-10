package ru.smart.identifier.dataproviders.postgres.repository

import org.springframework.data.repository.CrudRepository
import ru.smart.identifier.dataproviders.postgres.entities.SmartClient
import java.util.Optional
import java.util.UUID

@Deprecated("CompanyRepository")
interface ClientRepository : CrudRepository<SmartClient, UUID> {

    fun findByClientUUIDAndClientDeletedFalse(clientUUID: UUID) : Optional<SmartClient>

    fun existsByClientUUIDAndClientDeletedFalse(clientUUID: UUID) : Boolean

    fun existsByClientNameIgnoreCaseAndClientDeletedFalse(clientName: String) : Boolean

    fun existsByClientNameIgnoreCaseAndClientUUIDNotAndClientDeletedFalse(
        clientName: String,
        clientUUID: UUID,
    ) : Boolean

}