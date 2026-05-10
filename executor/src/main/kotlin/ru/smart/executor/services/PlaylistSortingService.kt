package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylistContent
import ru.smart.executor.dataproviders.postgres.repository.PlaylistContentRepository
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.events.PlaylistChangeEvent
import ru.smart.common.api.utils.toStartTimestamp
import java.time.LocalDate
import java.util.*
import kotlin.math.ceil

@Service
class PlaylistSortingService(
    private val playlistRepository: PlaylistRepository,
    private val playlistContentRepository: PlaylistContentRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)
    private val presentDay = LocalDate.now().toStartTimestamp()

    @EventListener(PlaylistChangeEvent::class)
    fun handlePlaylistChangeEvent(event: PlaylistChangeEvent) {
        logger.info("PlaylistSortingService received handlePlaylistChangeEvent by event: $event.")

        val playlist = playlistRepository.findByPlaylistUUIDAndPlaylistDeletedFalse(event.playlistUUID).get()

        val playlistContentsToSort = playlistContentRepository
            .findActiveByPlaylistUUIDAndNotDeleted(playlist.playlistUUID, presentDay)

        val sortedPlaylistContents = sort(playlistContentsToSort).joinToString(",")
        playlist.playlistContentsSort = sortedPlaylistContents
        playlistRepository.save(playlist)

        logger.info("PlaylistSortingService updated handlePlaylistSortEvent with sorted playlist contents: $sortedPlaylistContents")
    }

    fun sort(playlistContents: List<SmartPlaylistContent>): List<UUID> {
        logger.info("PlaylistSortingService executing sort method to sort playlist contents: $playlistContents")

        if (playlistContents.isEmpty()) return emptyList()

        val sortResult = mutableListOf<UUID>()
        val minRepeat = playlistContents.minOf { it.playlistContentRepeat }

        val contentToShowInCycle = playlistContents
            .associateWith { content -> ceil(content.playlistContentRepeat.toDouble() / minRepeat).toInt() }
            .toMutableMap()

        while (contentToShowInCycle.isNotEmpty()) {
            val currentCycle = mutableListOf<UUID>()
            val clientsInCurrentCycle = mutableSetOf<UUID>()

            val iterator = contentToShowInCycle.entries.iterator()
            while (iterator.hasNext()) {
                val (content, showsInCycle) = iterator.next()

                if (clientsInCurrentCycle.contains(content.clientUUID)) continue

                currentCycle.add(content.contentUUID)
                clientsInCurrentCycle.add(content.clientUUID)

                if (showsInCycle == 1) {
                    iterator.remove()
                } else {
                    contentToShowInCycle[content] = showsInCycle - 1
                }
            }

            sortResult.addAll(currentCycle)
        }

        logger.info("PlaylistSortingService executed sort playlist contents with sort result: $sortResult")
        return sortResult
    }

}