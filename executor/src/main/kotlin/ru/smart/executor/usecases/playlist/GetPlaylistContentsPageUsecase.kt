package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.projections.playlist.PlaylistContentProjection
import ru.smart.executor.dataproviders.postgres.repository.PlaylistContentRepository
import ru.smart.executor.entities.request.playlist.GetPlaylistContentPageApiRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.playlist.PlaylistContentApiModel
import ru.smart.executor.usecases.access.CheckPlaylistAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.common.api.utils.toDateResponseString
import ru.smart.executor.util.page.getPageRequest
import ru.smart.executor.util.page.getPageResponseApiModel
import java.sql.Timestamp
import java.time.LocalDate
import java.util.*

@Service
class GetPlaylistContentsPageUsecase(
    private val playlistContentRepository: PlaylistContentRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkPlaylistAccessUsecase: CheckPlaylistAccessUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(
        playlistUUID: UUID,
        request: GetPlaylistContentPageApiRequest
    ) : PageResponseApiModel<PlaylistContentApiModel> {
        logger.info("GetPlaylistContentsUsecase executing by playlistUUID: $playlistUUID with page request: $request")
        val allowedFields = getAllowedSortablePlaylistContentPageFields()
        val pageable = request.getPageRequest(allowedFields, "playlistContentUUID")
        val user = getUserFromContextUsecase.execute()
        checkPlaylistAccessUsecase.execute(playlistUUID, user)

        val playlistContentProjection = playlistContentRepository.findPlaylistContentPage(
            playlistUUID,
            request.search,
            pageable
        )

        val nowDateTime = Timestamp.valueOf(LocalDate.now().atStartOfDay())
        val items = playlistContentProjection.content.map {
            PlaylistContentApiModel(
                playlistContentUUID = it.playlistContentUUID,
                contentName = it.contentName,
                contentRepeat = it.contentRepeat,
                contentIsActive = contentIsActive(it, nowDateTime),
                contentHeight = it.contentHeight,
                contentWidth = it.contentWidth,
                contentSize = it.contentSize,
                contentDuration = it.contentDuration,
                contentType = it.contentType,
                coverUUID = it.coverUUID,
                fileType = it.fileType,
                contentStartDateTime = it.contentStartDateTime?.toDateResponseString(),
                contentEndDateTime = it.contentEndDateTime?.toDateResponseString()
            )
        }

        return playlistContentProjection.getPageResponseApiModel(items)
    }

    private fun getAllowedSortablePlaylistContentPageFields() : Set<String> {
        return setOf(
            "contentName",
            "coverUUID",
            "fileType",
            "contentOrder",
            "contentRepeat",
            "contentDuration",
            "contentWidth",
            "contentHeight",
            "contentType",
            "contentSize",
            "contentStartDateTime",
            "contentEndDateTime",
            "created",
            "updated"
        )
    }

    private fun contentIsActive(content: PlaylistContentProjection, nowDateTime: Timestamp): Boolean {
        val startDateTime = content.contentStartDateTime
        val endDateTime = content.contentEndDateTime
        val startIsActive = startDateTime == null || startDateTime <= nowDateTime
        val endIsActive = endDateTime == null || nowDateTime <= endDateTime
        return startIsActive && endIsActive
    }
}