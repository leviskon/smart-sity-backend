package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartDashboardPlaylist
import ru.smart.executor.dataproviders.postgres.repository.DashboardPlaylistRepository
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.request.dashboard.AddDashboardPlaylistsApiRequest
import ru.smart.executor.usecases.access.CheckDashboardAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID
import javax.transaction.Transactional

@Service
class AddDashboardPlaylistsUsecase(
    private val dashboardRepository: DashboardRepository,
    private val dashboardPlaylistRepository: DashboardPlaylistRepository,
    private val playlistRepository: PlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkDashboardAccessUsecase: CheckDashboardAccessUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(
        dashboardUUID: UUID,
        request: AddDashboardPlaylistsApiRequest
    ) {
        logger.info("AddDashboardPlaylistsUsecase executing by dashboardUUID: $dashboardUUID for request: $request")
        val user = getUserFromContextUsecase.execute()
        checkDashboardAccessUsecase.execute(dashboardUUID, user)
        dashboardRepository
            .existsByDashboardUUIDAndDashboardDeletedFalse(dashboardUUID)
            .takeIf { !it }
            ?.also { throw SmartNotFoundException(
                translationService.translate("validation.dashboard.not.found.by.uuid", dashboardUUID))
            }

        val playlists = playlistRepository.findAllByPlaylistUUIDIsInAndPlaylistDeletedFalse(request.playlistUUIDs)

        if (playlists.size < request.playlistUUIDs.size) {
            (request.playlistUUIDs - playlists.map { it.playlistUUID }.toSet()).also { notFoundUUIDs ->
                if (notFoundUUIDs.isNotEmpty()) {
                    throw SmartValidationException(
                        translationService.translate("validation.dashboard.add.playlist"),
                        listOf(ExceptionFieldValidationDetail(
                            "playlistUUIDs",
                            translationService.translate(
                                "validation.playlist.not.found.by.uuids", notFoundUUIDs.joinToString(", ")
                            )
                        ))
                    )
                }
            }
        }

        val existPlaylistNames = dashboardPlaylistRepository
            .findActivePlaylistNamesByDashboardUUID(dashboardUUID, request.playlistUUIDs)

        if (existPlaylistNames.isNotEmpty()) {
            throw SmartValidationException(
                translationService.translate("validation.dashboard.add.playlist"),
                listOf(ExceptionFieldValidationDetail(
                    "playlistUUIDs",
                    translationService.translate(
                        "validation.dashboard.playlist.already.added", existPlaylistNames.joinToString(", ")
                    )
                ))
            )
        }

        val dashboardPlaylists = request.playlistUUIDs.map { playlistUUID ->
            SmartDashboardPlaylist(
                playlistUUID = playlistUUID,
                dashboardUUID = dashboardUUID,
                createdBy = user.userName,
                updateBy = user.userName
            )
        }

        dashboardPlaylistRepository.saveAll(dashboardPlaylists)
    }

}