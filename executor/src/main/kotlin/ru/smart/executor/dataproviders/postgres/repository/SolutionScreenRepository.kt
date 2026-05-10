package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import ru.smart.executor.dataproviders.postgres.entities.SmartSolutionScreen
import java.util.UUID

interface SolutionScreenRepository : JpaRepository<SmartSolutionScreen, UUID> {
    fun findAllBySolutionUUIDAndScreenDeletedFalse(solutionUUID: UUID): List<SmartSolutionScreen>

    fun findAllByPlaylistUUIDInAndScreenDeletedFalse(playlistUUIDs: Set<UUID>): List<SmartSolutionScreen>

    fun findAllBySolutionUUIDInAndScreenDeletedFalse(solutionUUIDs: Set<UUID>): List<SmartSolutionScreen>

    @Query("""
        SELECT s
        FROM SmartSolutionScreen s
        WHERE (s.solutionUUID = :solutionUUID AND s.screenDeleted = false)
          OR s.screenUUID IN :screenUUIDs
    """)
    fun findAllBySolutionUUIDOrScreenUUIDs(solutionUUID: UUID, screenUUIDs: Set<UUID>): List<SmartSolutionScreen>

    @Modifying
    @Query("""
        UPDATE SmartSolutionScreen s
           SET s.screenDeleted = true, s.updated = CURRENT_TIMESTAMP
        WHERE s.screenDeleted = false
           AND s.screenUUID in :screenUUIDs
    """)
    fun softDeleteAllByScreenUUIDIn(screenUUIDs: Set<UUID>)
}