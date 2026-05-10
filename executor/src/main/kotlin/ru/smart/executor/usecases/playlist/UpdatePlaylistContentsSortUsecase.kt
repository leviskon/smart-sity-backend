package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.PlaylistContentRepository
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.request.playlist.UpdatePlaylistContentsSortApiRequest
import ru.smart.executor.usecases.access.CheckPlaylistAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.common.api.utils.toStartTimestamp
import java.time.LocalDate
import java.util.UUID
import javax.transaction.Transactional

@Service
class UpdatePlaylistContentsSortUsecase(
    private val playlistContentRepository: PlaylistContentRepository,
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkPlaylistAccessUsecase: CheckPlaylistAccessUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)
    private val presentDate = LocalDate.now().toStartTimestamp()

    @Transactional
    fun execute(playlistUUID: UUID, request: List<UpdatePlaylistContentsSortApiRequest>) {
        logger.info("UpdatePlaylistContentsSortUsecase executing sort playlist contents for request$ $request")
        val user = getUserFromContextUsecase.execute()

        val playlist = playlistRepository
            .findByPlaylistUUIDAndPlaylistDeletedFalse(playlistUUID)
            .orElseThrow { SmartNotFoundException(
                translationService.translate(
                    "validation.playlist.not.found.by.uuid", playlistUUID
                ))
            }

        checkPlaylistAccessUsecase.execute(playlistUUID, user)

        val sortedContentUUIDs = request.sortedBy { it.sortOrder }.map { it.contentUUID }
        val uniqueContentUUIDs = sortedContentUUIDs.toSet()
        val playlistContents = playlistContentRepository
            .findActivePlaylistContentsByPlaylistUUIDAndContentUUIDs(uniqueContentUUIDs, playlistUUID, presentDate)

        if (playlistContents.size != uniqueContentUUIDs.size) {
            if (playlistContents.size > uniqueContentUUIDs.size) {
                (playlistContents - sortedContentUUIDs.toSet()).also { notFoundUUIDs ->
                    throw SmartNotFoundException(
                        translationService.translate(
                            "validation.content.not.found.in.request.by.uuids", notFoundUUIDs.joinToString(", ")
                        )
                    )
                }
            }

            (uniqueContentUUIDs - playlistContents.map { it.contentUUID }.toSet()).also { notFoundUUIDs ->
                throw SmartNotFoundException(
                    translationService.translate(
                        "validation.content.not.found.in.db.by.uuids", notFoundUUIDs.joinToString(", ")
                    )
                )
            }
        }

        playlist.playlistContentsSort = sortedContentUUIDs.joinToString(",")
        playlist.updatedBy = user.userName
        playlistRepository.save(playlist)
    }

}