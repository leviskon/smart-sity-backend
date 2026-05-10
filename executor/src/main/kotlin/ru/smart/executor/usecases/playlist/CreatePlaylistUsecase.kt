package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartForbiddenException
import ru.smart.common.TranslationService
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylist
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.request.playlist.CreatePlaylistApiRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import javax.transaction.Transactional

@Service
class CreatePlaylistUsecase(
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(
        request: CreatePlaylistApiRequest
    ) : SmartPlaylist {
        logger.info("CreatePlaylistUsecase executing with request: $request")

        val user = getUserFromContextUsecase.execute()

        if (user.clientUUID == null && user.groupName != UserGroupEnum.ADMIN) {
            throw SmartForbiddenException(translationService.translate("permission.denied"))
        }

        val playlist = SmartPlaylist(
            playlistName = request.playlistName,
            playlistDisplayOrder = false,
            createdBy = user.userName,
            updatedBy = user.userName,
            clientUUID = if (user.groupName == UserGroupEnum.CLIENT) { user.clientUUID } else { null },
        )

        return playlistRepository.save(playlist)
    }

}