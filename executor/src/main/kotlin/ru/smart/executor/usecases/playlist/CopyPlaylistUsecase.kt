package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylist
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.request.playlist.CopyPlaylistApiRequest
import ru.smart.executor.usecases.access.CheckPlaylistAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*
import javax.transaction.Transactional

@Service
class CopyPlaylistUsecase(
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkPlaylistAccessUsecase: CheckPlaylistAccessUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: CopyPlaylistApiRequest) : SmartPlaylist {
        logger.info("CopyPlaylistUsecase executing with request: $request")
        val playlistUUID = UUID.fromString(request.playlistUUID)
        val playlistToCopy = playlistRepository
            .findByPlaylistUUIDAndPlaylistDeletedFalse(playlistUUID)
            .orElseThrow {SmartNotFoundException(
                translationService.translate(
                    "validation.playlist.not.found.by.uuid", request.playlistUUID
                )
            )}

        val user = getUserFromContextUsecase.execute()
        checkPlaylistAccessUsecase.execute(playlistUUID, user)
        val copyPlaylist = playlistToCopy.copy(
            playlistUUID = UUID.randomUUID(),
            createdBy = user.userName,
            updatedBy = user.userName,
        )

        return playlistRepository.save(copyPlaylist)
    }

}