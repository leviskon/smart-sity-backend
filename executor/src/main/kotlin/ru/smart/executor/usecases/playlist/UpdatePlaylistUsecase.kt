package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylist
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.request.playlist.UpdatePlaylistApiRequest
import ru.smart.executor.usecases.access.CheckPlaylistAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import javax.transaction.Transactional

@Service
class UpdatePlaylistUsecase(
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkPlaylistAccessUsecase: CheckPlaylistAccessUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(
        request: UpdatePlaylistApiRequest
    ) : SmartPlaylist {
        logger.info("UpdatePlaylistUsecase executing with request: $request")

        val playlist = playlistRepository
            .findByPlaylistUUIDAndPlaylistDeletedFalse(request.playlistUUID)
            .orElseThrow {SmartNotFoundException(
                translationService.translate(
                    "validation.playlist.not.found.by.uuid", request.playlistUUID
                )
            )}

        val user = getUserFromContextUsecase.execute()
        checkPlaylistAccessUsecase.execute(playlist.playlistUUID, user)
        playlist.playlistName = request.playlistName
        playlist.updatedBy = user.userName
        return playlistRepository.save(playlist)
    }

}