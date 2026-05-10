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
import ru.smart.executor.entities.request.playlist.UpdatePlaylistContentApiRequest
import ru.smart.executor.events.PlaylistChangeEvent
import ru.smart.executor.usecases.access.CheckPlaylistAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID
import javax.transaction.Transactional

@Service
class UpdatePlaylistContentsUsecase(
    private val playlistRepository: PlaylistRepository,
    private val playlistContentRepository: PlaylistContentRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val eventPublisher: ApplicationEventPublisher,
    private val checkPlaylistAccessUsecase: CheckPlaylistAccessUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(playlistUUID: UUID, request: List<UpdatePlaylistContentApiRequest>) {
        logger.info("UpdatePlaylistContentsUsecase executing by playlistUUID: $playlistUUID for request: $request")

        playlistRepository
            .existsByPlaylistUUIDAndPlaylistDeletedFalse(playlistUUID)
            .takeIf { !it }
            ?.also { throw SmartNotFoundException(
                translationService.translate("validation.dashboard.not.found.by.uuid", playlistUUID)
            )}

        val playlistContentUUIDs = request.map { it.playlistContentUUID }.toSet()
        val playlistContents = playlistContentRepository
            .findAllByPlaylistContentUUIDInAndPlaylistContentDeletedFalse(playlistContentUUIDs)

        if (playlistContents.size < playlistContentUUIDs.size) {
            (playlistContentUUIDs - playlistContents.map { it.playlistContentUUID }.toSet())
                .also { notFoundUUIDs ->
                    throw SmartValidationException(
                        translationService.translate("validation.playlist.update.sort.content"),
                        listOf(
                            ExceptionFieldValidationDetail(
                            "playlistContentUUID",
                            translationService.translate(
                                "validation.content.not.found.by.uuids", notFoundUUIDs.joinToString(", ")
                            )
                        ))
                    )
                }
        }

        val user = getUserFromContextUsecase.execute()
        checkPlaylistAccessUsecase.execute(playlistUUID, user)
        request.forEach { updateRequest ->
            val playlistContent = playlistContents
                .find { it.playlistContentUUID == updateRequest.playlistContentUUID }
                ?: throw SmartNotFoundException(
                    translationService.translate(
                        "validation.content.not.found.by.uuid", updateRequest.playlistContentUUID
                    )
                )

            playlistContent.playlistContentRepeat = updateRequest.playlistContentRepeat
            playlistContent.updatedBy = user.userName
        }

        playlistContentRepository.saveAll(playlistContents)
        eventPublisher.publishEvent(PlaylistChangeEvent(this, playlistUUID))
    }

}