package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylistContent
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.dataproviders.postgres.repository.PlaylistContentRepository
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.request.playlist.AddPlaylistContentsApiRequest
import ru.smart.executor.events.PlaylistChangeEvent
import ru.smart.executor.usecases.access.CheckPlaylistAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*
import javax.transaction.Transactional

@Service
class AddPlaylistContentsUsecase(
    private val playlistContentRepository: PlaylistContentRepository,
    private val playlistRepository: PlaylistRepository,
    private val contentRepository: ContentRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val applicationEventPublisher: ApplicationEventPublisher,
    private val checkPlaylistAccessUsecase: CheckPlaylistAccessUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(playlistUUID: UUID, request: AddPlaylistContentsApiRequest) {
        logger.info("AddPlaylistContentsUsecase executing for request by playlistUUID: $playlistUUID with request: $request")

        val user = getUserFromContextUsecase.execute()
        checkPlaylistAccessUsecase.execute(playlistUUID, user)

        playlistRepository
            .existsByPlaylistUUIDAndPlaylistDeletedFalse(playlistUUID)
            .takeIf{ !it }
            ?.also{ throw SmartNotFoundException(
                translationService.translate("validation.playlist.not.found.by.uuid", playlistUUID)
            )}

        val contents = contentRepository.findAllByContentUUIDIsInAndContentDeletedFalse(request.contentUUIDs)

        if (contents.size < request.contentUUIDs.size) {
            (request.contentUUIDs - contents.map { it.contentUUID }.toSet()).also { notFoundUUIDs ->
                if (notFoundUUIDs.isNotEmpty()) {
                    throw SmartValidationException(
                        translationService.translate("validation.playlist.add.content"),
                        listOf(ExceptionFieldValidationDetail(
                            "contentUUIDs",
                            translationService.translate(
                                "validation.content.not.found.by.uuids", notFoundUUIDs.joinToString(", ")
                            )
                        ))
                    )
                }
            }
        }

        val existPlaylistContents = playlistContentRepository.findByPlaylistUUIDAndNotDeleted(playlistUUID)
        val newPlaylistContents = mutableListOf<SmartPlaylistContent>()
        val existingContentUUIDs = existPlaylistContents.map { it.contentUUID }.toSet()

        contents.forEach { content ->
            if (!existingContentUUIDs.contains(content.contentUUID)) {
                val newContent = SmartPlaylistContent(
                    playlistUUID = playlistUUID,
                    contentUUID = content.contentUUID,
                    clientUUID = content.clientUUID,
                    createdBy = user.userName,
                    updatedBy = user.userName
                )

                newPlaylistContents.add(newContent)
            } else {
                throw SmartValidationException(
                    translationService.translate("validation.playlist.add.content"),
                    listOf(ExceptionFieldValidationDetail(
                        "contentUUIDs",
                        translationService.translate(
                            "validation.playlist.content.exist", content.contentName
                        )
                    ))
                )
            }
        }

        playlistContentRepository.saveAll(newPlaylistContents)
        applicationEventPublisher.publishEvent(PlaylistChangeEvent(this, playlistUUID))
    }

}