package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.isNotNullOrBlank
import ru.smart.executor.domain.content.entities.SmartContent
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.dataproviders.postgres.repository.PlaylistContentRepository
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.response.content.ContentApiModel
import ru.smart.executor.services.PlaylistSortingService
import ru.smart.executor.usecases.access.CheckPlaylistAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.common.api.utils.toStartTimestamp
import java.time.LocalDate
import java.util.*
import javax.transaction.Transactional

@Service
class GetSortedPlaylistContentsUsecase(
    private val playlistRepository: PlaylistRepository,
    private val playlistContentRepository: PlaylistContentRepository,
    private val translationService: TranslationService,
    private val contentRepository: ContentRepository,
    private val playlistSortingService: PlaylistSortingService,
    private val checkPlaylistAccessUsecase: CheckPlaylistAccessUsecase,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)
    private val presentDay = LocalDate.now().toStartTimestamp()

    @Transactional
    fun execute(playlistUUID: UUID): List<ContentApiModel> {
        logger.info("GetSortedPlaylistContentsUsecase executing for playlist by playlistUUID: $playlistUUID")
        val user = getUserFromContextUsecase.execute()

        val playlist = playlistRepository
            .findByPlaylistUUIDAndPlaylistDeletedFalse(playlistUUID)
            .orElseThrow {
                SmartNotFoundException(
                    translationService.translate("validation.playlist.not.found.by.uuid", playlistUUID)
                )
            }

        checkPlaylistAccessUsecase.execute(playlistUUID, user)

        val activePlaylistContents = playlistContentRepository
            .findActiveByPlaylistUUIDAndNotDeleted(playlistUUID, presentDay)

        val sortedContentUUIDs = playlist.playlistContentsSort
            .takeIf { it.isNotNullOrBlank() }
            ?.split(",")
            ?.map{ UUID.fromString(it) }

        if (!sortedContentUUIDs.isNullOrEmpty() || activePlaylistContents.isNotEmpty()) {
            val uniqueSortedContentUUIDs = sortedContentUUIDs?.toSet()
            val contentUUIDs = activePlaylistContents.map { it.contentUUID }.toSet()
            val contents = contentRepository.findAllByContentUUIDIsInAndContentDeletedFalse(contentUUIDs)

            return if (uniqueSortedContentUUIDs != contentUUIDs) {
                val newSortedContentUUIDs = playlistSortingService.sort(activePlaylistContents)
                playlist.playlistContentsSort = newSortedContentUUIDs.joinToString(",")
                playlistRepository.save(playlist)
                mapToContentApiModel(newSortedContentUUIDs, contents)
            } else {
                mapToContentApiModel(sortedContentUUIDs, contents)
            }
        }

        return emptyList()
    }

    private fun mapToContentApiModel(contentUUIDs: List<UUID>, contents: List<SmartContent>): List<ContentApiModel> {
        return contentUUIDs.mapNotNull { contentUUID ->
            contents.find { it.contentUUID == contentUUID }?.let {
                ContentApiModel(
                    contentUUID = it.contentUUID,
                    contentName = it.contentName,
                    contentHeight = it.contentHeight,
                    contentWidth = it.contentWidth,
                    contentType = it.contentType,
                    contentSize = it.contentSize,
                    contentDuration = it.contentDuration,
                    coverUUID = it.coverUUID,
                    fileUUID = it.fileUUID,
                    fileType = it.fileType
                )
            }
        }
    }
}
