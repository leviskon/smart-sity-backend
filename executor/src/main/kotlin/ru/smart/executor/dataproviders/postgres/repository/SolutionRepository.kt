package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import ru.smart.executor.dataproviders.postgres.entities.SmartSolution
import java.util.Optional
import java.util.UUID

interface SolutionRepository : JpaRepository<SmartSolution, UUID>, JpaSpecificationExecutor<SmartSolution> {
    fun findBySolutionUUIDAndSolutionDeletedFalse(solutionUUID: UUID): Optional<SmartSolution>

    fun findAllBySolutionUUIDInAndSolutionDeletedFalse(solutionUUIDs: Set<UUID>): List<SmartSolution>
}