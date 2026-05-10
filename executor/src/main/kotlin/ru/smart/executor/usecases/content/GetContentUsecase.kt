package ru.smart.executor.usecases.content

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.response.content.ContentWithPlaylistsApiModel
import ru.smart.executor.usecases.access.CheckContentAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toContentWithPlaylistsApiModel
import ru.smart.executor.util.convert.toPlaylistApiModel
import java.util.*

@Service
class GetContentUsecase(
    private val contentRepository: ContentRepository,
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkContentAccessUsecase: CheckContentAccessUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(contentUUID: UUID) : ContentWithPlaylistsApiModel {
        logger.info("GetDashboardContentUsecase executing by contentUUID: $contentUUID")

        val content = contentRepository
            .findByContentUUIDAndContentDeletedFalse(contentUUID)
            .orElseThrow {SmartNotFoundException(
                translationService.translate("validation.content.not.found.by.uuid", contentUUID)
            )}

        val user = getUserFromContextUsecase.execute()
        checkContentAccessUsecase.execute(user, content.clientUUID)

        val playlists = playlistRepository
            .findAllByDashboardContentUUID(contentUUID)
            .map { it.toPlaylistApiModel() }

        return content.toContentWithPlaylistsApiModel(playlists)
    }
}