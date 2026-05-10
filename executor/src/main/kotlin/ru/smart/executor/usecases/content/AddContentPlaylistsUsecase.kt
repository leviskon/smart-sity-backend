package ru.smart.executor.usecases.content

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylistContent
import ru.smart.executor.dataproviders.postgres.repository.PlaylistContentRepository
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.response.playlist.PlaylistApiModel
import java.util.*

@Service
class AddContentPlaylistsUsecase(
    private val playlistContentRepository: PlaylistContentRepository,
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(
        playlistUUIDs: List<UUID>? = null,
        contentUUID: UUID,
        clientUUID: UUID,
        createdBy: String? = null,
    ) : List<PlaylistApiModel> {
        logger.info("CreatePlaylistContentByPlaylistUUIDsUsecase executing for request: " +
                "contentUUID=$contentUUID, playlistUUIDs=$playlistUUIDs, createdBy=$createdBy")

        if (playlistUUIDs.isNullOrEmpty()) return emptyList()

        val playlists = playlistRepository.findActivePlaylistApiModels(playlistUUIDs)

        if(playlists.size < playlistUUIDs.size) {
            (playlistUUIDs - playlists.map { it.playlistUUID }.toSet()).also { notFoundUUIDs ->
                if (notFoundUUIDs.isNotEmpty()) {
                    throw SmartValidationException(
                        translationService.translate("validation.playlist.add.content"),
                        listOf(ExceptionFieldValidationDetail(
                            "playlistUUIDs",
                            translationService.translate("validation.playlist.not.found.by.uuids", notFoundUUIDs.joinToString(", "))
                        ))
                    )
                }
            }
        }

        val existPlaylistContents = playlistContentRepository
            .findActivePlaylistContentsByPlaylistUUIDs(playlistUUIDs)

        val groupedContents = existPlaylistContents.groupBy { it.playlistUUID }
        val updatedContents = mutableSetOf<SmartPlaylistContent>()

        groupedContents.forEach { (playlistUUID) ->

            val newContent = SmartPlaylistContent(
                playlistUUID = playlistUUID,
                contentUUID = contentUUID,
                clientUUID = clientUUID,
                createdBy = createdBy,
                updatedBy = createdBy
            )

            updatedContents.add(newContent)
        }

        playlistContentRepository.saveAll(updatedContents)
        return playlists
    }
}