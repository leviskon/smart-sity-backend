package ru.smart.executor.usecases.access

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartForbiddenException
import ru.smart.common.TranslationService
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartUser
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import java.util.*

@Service
class CheckPlaylistAccessUsecase(
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(playlistUUID: UUID, user: SmartUser) {
        logger.info("Checking playlist access for user with UUID: ${user.userUUID} and playlist UUID: $playlistUUID")
        val isUserPlaylist = playlistRepository.isUserPlaylist(playlistUUID, user.clientUUID)

        if (!isUserPlaylist && user.groupName != UserGroupEnum.ADMIN && user.groupName != UserGroupEnum.DASHBOARD) {
            throw SmartForbiddenException(
                translationService.translate("error.auth.forbidden.playlist.access")
            )
        }
    }
}