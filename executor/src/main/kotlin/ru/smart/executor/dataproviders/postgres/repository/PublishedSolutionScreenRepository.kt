package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.smart.executor.dataproviders.postgres.entities.SmartPublishedSolutionScreen
import java.util.UUID

interface PublishedSolutionScreenRepository : JpaRepository<SmartPublishedSolutionScreen, UUID> {
    fun findAllBySolutionUUIDAndScreenDeletedFalse(
        solutionUUID: UUID
    ): List<SmartPublishedSolutionScreen>
}