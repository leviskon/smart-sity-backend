package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.events.DeletePlaylistsEvent
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*
import javax.transaction.Transactional

@Service
class DeletePlaylistsUsecase(
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val applicationEventPublisher: ApplicationEventPublisher
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(playlistUUIDs: Set<UUID>) {
        logger.info("DeletePlaylistsUsecase executing by playlistUUIDs: $playlistUUIDs")
        val user = getUserFromContextUsecase.execute()
        val playlists = playlistRepository.findAllByPlaylistUUIDIsInAndPlaylistDeletedFalse(playlistUUIDs)

        if (playlists.size < playlistUUIDs.size) {
            (playlistUUIDs - playlists.map{ it.playlistUUID }.toSet())
                .also { notFoundUUIs ->
                    if (notFoundUUIs.isNotEmpty()) {
                        throw SmartNotFoundException(
                            translationService.translate(
                                "validation.playlist.not.found.by.uuids", notFoundUUIs.joinToString(", ")
                            )
                        )
                    }
                }
        }

        val deletedPlaylists = mutableSetOf<UUID>()
        playlists.forEach {
            it.playlistDeleted = true
            it.updatedBy = user.userName
            deletedPlaylists.add(it.playlistUUID)
        }

        playlistRepository.saveAll(playlists)
        val deletePlaylistsEvent = DeletePlaylistsEvent(this, deletedPlaylists)
        applicationEventPublisher.publishEvent(deletePlaylistsEvent)
    }
}