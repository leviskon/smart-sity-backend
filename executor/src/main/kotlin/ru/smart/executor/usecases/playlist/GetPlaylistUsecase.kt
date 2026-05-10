package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylist
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.usecases.access.CheckPlaylistAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*

@Service
class GetPlaylistUsecase(
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkPlaylistAccessUsecase: CheckPlaylistAccessUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(playlistUUID: String) : SmartPlaylist {
        logger.info("GetPlaylistUsecase executing by playlistUUID: $playlistUUID")
        val user = getUserFromContextUsecase.execute()

        val playlist = playlistRepository
            .findByPlaylistUUIDAndPlaylistDeletedFalse(UUID.fromString(playlistUUID))
            .orElseThrow {SmartNotFoundException(
                translationService.translate(
                    "validation.playlist.not.found.by.uuid", playlistUUID
                )
            )}

        checkPlaylistAccessUsecase.execute(playlist.playlistUUID, user)
        return playlist
    }

}

