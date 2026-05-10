package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.PlaylistContentRepository
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.request.playlist.DeletePlaylistContentsApiRequest
import ru.smart.executor.events.PlaylistChangeEvent
import ru.smart.executor.usecases.access.CheckPlaylistAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*

@Service
class DeletePlaylistContentsUsecase(
    private val playlistContentRepository: PlaylistContentRepository,
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val eventPublisher: ApplicationEventPublisher,
    private val checkPlaylistAccessUsecase: CheckPlaylistAccessUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(playlistUUID: UUID, request: DeletePlaylistContentsApiRequest) {
        logger.info("DeletePlaylistContentsUsecase executing for request: $request")
        val user = getUserFromContextUsecase.execute()

        playlistRepository
            .existsByPlaylistUUIDAndPlaylistDeletedFalse(playlistUUID)
            .takeIf { !it }
            ?.also { throw SmartNotFoundException(
                translationService.translate("validation.dashboard.not.found.by.uuid", playlistUUID)
            )}

        checkPlaylistAccessUsecase.execute(playlistUUID, user)

        val playlistContents = playlistContentRepository
            .findAllByPlaylistContentUUIDInAndPlaylistContentDeletedFalse(request.playlistContentUUIDs)

        if (playlistContents.size < request.playlistContentUUIDs.size) {
            (request.playlistContentUUIDs - playlistContents.map { it.contentUUID }.toSet())
                .also { notFoundUUIDs ->
                    throw SmartValidationException(
                        translationService.translate("validation.playlist.delete.content"),
                        listOf(ExceptionFieldValidationDetail(
                            "playlistContentUUIDs",
                            translationService.translate(
                                "validation.content.not.found.by.uuids", notFoundUUIDs.joinToString(", ")
                            )
                        ))
                    )
                }
        }

        playlistContents
            .forEach {
                it.playlistContentDeleted = true
                it.updatedBy = user.userName
            }

        playlistContentRepository.saveAll(playlistContents)
        eventPublisher.publishEvent(PlaylistChangeEvent(this, playlistUUID))
    }
}