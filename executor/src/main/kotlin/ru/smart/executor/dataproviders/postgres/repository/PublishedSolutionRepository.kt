package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import ru.smart.executor.dataproviders.postgres.entities.SmartPublishedSolution
import java.util.Optional
import java.util.UUID

interface PublishedSolutionRepository : JpaRepository<SmartPublishedSolution, UUID> {
    fun findBySolutionUUIDAndSolutionDeletedFalse(solutionUUID: UUID): Optional<SmartPublishedSolution>

    @Query("""
        SELECT ps.*
        FROM smart_solution_drafts s
        INNER JOIN smart_solutions ps ON s.solution_uuid = ps.solution_uuid
        WHERE s.solution_draft_deleted = false
        AND ps.solution_deleted = false 
        AND s.solution_draft_uuid = :solutionDraftUUID
    """, nativeQuery = true)
    fun findBySolutionDraftUUIDAndSolutionDeletedFalse(@Param("solutionDraftUUID") solutionUUID: UUID) : Optional<SmartPublishedSolution>
}