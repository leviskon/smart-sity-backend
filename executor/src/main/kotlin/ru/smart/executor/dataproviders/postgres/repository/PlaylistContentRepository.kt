package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylistContent
import ru.smart.executor.dataproviders.postgres.projections.playlist.PlaylistContentProjection
import java.sql.Timestamp
import java.util.UUID

interface PlaylistContentRepository : CrudRepository<SmartPlaylistContent, UUID> {

    fun findAllByPlaylistContentUUIDInAndPlaylistContentDeletedFalse(playlistContentUUIDs: Set<UUID>) : List<SmartPlaylistContent>

    @Query("""
        SELECT pc
        FROM SmartPlaylistContent pc
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID
        WHERE pc.playlistContentDeleted = false 
        AND c.contentDeleted = false 
        AND pc.playlistUUID IN :playlistUUID
    """)
    fun findActivePlaylistContentsByPlaylistUUIDs(playlistUUID: List<UUID>) : MutableSet<SmartPlaylistContent>

    @Query("""
        SELECT pc
        FROM SmartPlaylistContent pc
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID
        WHERE pc.playlistContentDeleted = false 
        AND pc.playlistUUID = :playlistUUID
        AND c.contentDeleted = false 
    """)
    fun findByPlaylistUUIDAndNotDeleted(playlistUUID: UUID) : MutableSet<SmartPlaylistContent>

    @Query("""
        SELECT
            pc.playlistContentUUID AS playlistContentUUID,
            c.contentName AS contentName,
            c.coverUUID AS coverUUID,
            c.fileType AS fileType,
            pc.playlistContentRepeat AS contentRepeat,
            c.contentDuration AS contentDuration,
            c.contentWidth AS contentWidth,
            c.contentHeight AS contentHeight,
            c.contentType AS contentType,
            c.contentSize AS contentSize,
            c.contentStartDateTime AS contentStartDateTime,
            c.contentEndDateTime AS contentEndDateTime,
            c.created AS created,
            c.updated AS updated
        FROM SmartPlaylistContent pc
        LEFT JOIN SmartPlaylist p ON pc.playlistUUID = p.playlistUUID
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID
        WHERE pc.playlistUUID = :playlistUUID
        AND pc.playlistContentDeleted = false 
        AND p.playlistDeleted = false 
        AND c.contentDeleted = false
        AND (COALESCE(:search, NULL) IS NULL OR LOWER(c.contentName) LIKE %:search%)
    """, countQuery = """
        SELECT COUNT(pc.playlistContentUUID)
        FROM SmartPlaylistContent pc
        LEFT JOIN SmartPlaylist p ON pc.playlistUUID = p.playlistUUID
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID
        WHERE pc.playlistUUID = :playlistUUID
        AND pc.playlistContentDeleted = false 
        AND p.playlistDeleted = false 
        AND c.contentDeleted = false
        AND (COALESCE(:search, NULL) IS NULL OR LOWER(c.contentName) LIKE %:search%)
    """)
    fun findPlaylistContentPage(
        playlistUUID: UUID,
        search: String?,
        pageable: Pageable
    ) : Page<PlaylistContentProjection>

    @Query("""
        SELECT pc
        FROM SmartPlaylistContent pc
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID
        WHERE pc.contentUUID IN :contentUUIDs
        AND pc.playlistContentDeleted = false 
        AND c.contentDeleted = false 
        AND (c.contentStartDateTime IS NULL OR c.contentStartDateTime <= :presentDay)
        AND (c.contentEndDateTime IS NULL OR c.contentEndDateTime >= :presentDay)
        AND pc.playlistUUID = :playlistUUID
    """)
    fun findActivePlaylistContentsByPlaylistUUIDAndContentUUIDs(
        contentUUIDs: Set<UUID>,
        playlistUUID: UUID,
        presentDay: Timestamp
    ) : List<SmartPlaylistContent>

    @Query("""
        SELECT pc
        FROM SmartPlaylistContent pc
        LEFT JOIN SmartContent c ON pc.contentUUID = c.contentUUID
        WHERE pc.playlistContentDeleted = false 
        AND pc.playlistUUID = :playlistUUID
        AND c.contentDeleted = false 
        AND (c.contentStartDateTime IS NULL OR c.contentStartDateTime <= :presentDay)
        AND (c.contentEndDateTime IS NULL OR c.contentEndDateTime >= :presentDay)
    """)
    fun findActiveByPlaylistUUIDAndNotDeleted(playlistUUID: UUID, presentDay: Timestamp) : List<SmartPlaylistContent>

}