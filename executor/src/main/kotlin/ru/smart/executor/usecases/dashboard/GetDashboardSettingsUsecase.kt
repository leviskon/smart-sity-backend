package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.entities.*
import ru.smart.common.isNotNullOrBlank
import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylist
import ru.smart.executor.dataproviders.postgres.entities.SmartPlaylistContent
import ru.smart.executor.dataproviders.postgres.repository.*
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.response.dashboard.DashboardPlaylistApiModel
import ru.smart.executor.entities.response.dashboard.DashboardSettingsApiModel
import ru.smart.executor.entities.response.setting.SettingApiModel
import ru.smart.executor.entities.response.video.VideoApiModel
import ru.smart.executor.services.PlaylistSortingService
import ru.smart.executor.usecases.currency.GetLastCurrencySettingsUsecase
import ru.smart.executor.usecases.weather.GetWeatherSettingsUsecase
import ru.smart.common.api.utils.toStartTimestamp
import java.time.LocalDate
import java.util.*

@Service
class GetDashboardSettingsUsecase(
    private val dashboardRepository: DashboardRepository,
    private val settingRepository: SettingRepository,
    private val getLastCurrencySettingsUsecase: GetLastCurrencySettingsUsecase,
    private val getWeatherSettingsUsecase: GetWeatherSettingsUsecase,
    private val translationService: TranslationService,
    private val playlistContentRepository: PlaylistContentRepository,
    private val playlistRepository: PlaylistRepository,
    private val playlistSortingService: PlaylistSortingService,
    private val contentRepository: ContentRepository,
    private val widgetRepository: WidgetRepository,
    private val getDashboardScheduleModeSettingUsecase: GetDashboardScheduleModeSettingUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)
    private val presentDate = LocalDate.now().toStartTimestamp()

    @Transactional
    fun execute(dashboardUUID: UUID) : DashboardSettingsApiModel {
        logger.info("GetDashboardSettingsUsecase executing with dashboardUUID $dashboardUUID")

        val dashboard = getDashboardWithPlaylist(dashboardUUID)
        val dashboardPlaylists = getSortedDashboardPlaylists(dashboard)

        return DashboardSettingsApiModel(
            deviceName = dashboard.dashboardName,
            deviceType = dashboard.dashboardType,
            settings = getDashboardSettings(dashboard),
            playlists = dashboardPlaylists,
            videos = dashboardPlaylists.flatMap { it.videos },
            widgets = getDashboardWidgets(dashboardUUID)
        )
    }

    private fun getDashboardWithPlaylist(dashboardUUID: UUID): SmartDashboard {
        return dashboardRepository.findByDashboardUUIDAndDashboardDeletedFalse(dashboardUUID)
            .orElseThrow {
                SmartNotFoundException(
                    translationService.translate("validation.dashboard.not.found.by.uuid", dashboardUUID)
                )
            }
    }

    private fun getSortedDashboardPlaylists(
        dashboard: SmartDashboard
    ): List<DashboardPlaylistApiModel> {
        return playlistRepository
            .findActiveDashboardPlaylists(dashboard.dashboardUUID)
            .map { playlist -> getSortedDashboardPlaylist(playlist)}
    }

    private fun getSortedDashboardPlaylist(playlist: SmartPlaylist): DashboardPlaylistApiModel {
        val sortedContentUUIDs = playlist.playlistContentsSort
            .takeIf { it.isNotNullOrBlank() }
            ?.split(",")
            ?.map { UUID.fromString(it) }

        val activeContents = getActiveContents(playlist.playlistUUID)
        val activeContentUUIDs = activeContents.map { it.contentUUID }.toSet()

        val playlistContents = if (sortedContentUUIDs?.toSet() != activeContentUUIDs.toSet()) {
            val newSortedContentUUIDs = playlistSortingService.sort(activeContents)
            updatePlaylistSorting(playlist, newSortedContentUUIDs)
            mapToVideoApiModels(newSortedContentUUIDs)
        } else {
            mapToVideoApiModels(sortedContentUUIDs)
        }

        return DashboardPlaylistApiModel(
            playlistUUID = playlist.playlistUUID,
            playlistName = playlist.playlistName,
            videos = playlistContents
        )
    }

    private fun getActiveContents(playlistUUID: UUID): List<SmartPlaylistContent> {
        return playlistContentRepository
            .findActiveByPlaylistUUIDAndNotDeleted(playlistUUID, presentDate)
    }

    private fun updatePlaylistSorting(playlist: SmartPlaylist, newSortedContentUUIDs: List<UUID>) {
        playlist.playlistContentsSort = newSortedContentUUIDs.joinToString(",")
        playlistRepository.save(playlist)
    }

    private fun mapToVideoApiModels(contentUUIDs: List<UUID>?): List<VideoApiModel> {

        if (contentUUIDs != null) {
            val contents = contentRepository.findAllByContentUUIDIsInAndContentDeletedFalse(contentUUIDs.toSet())
            return contentUUIDs.mapNotNull { contentUUID ->
                contents.find { it.contentUUID == contentUUID }?.let {
                    VideoApiModel(
                        fileType = it.fileType,
                        fileUUID = it.fileUUID,
                        fullScreen = it.viewFullscreen
                    )
                }
            }
        }

        return emptyList()
    }

    private fun getDashboardSettings(dashboard: SmartDashboard): MutableList<SettingApiModel> {
        val settings = settingRepository.findAllByDashboardUUIDAndDashboardDeletedFalse(dashboard.dashboardUUID)
            .map { SettingApiModel(it.settingType, it.settingName, it.settingValue) }
            .toMutableList()

        getDashboardScheduleModeSettingUsecase.execute(dashboard.scheduleUUID)
            ?.let { settings.addAll(it) }

        settings.addAll(getLastCurrencySettingsUsecase.execute())
        settings.addAll(getWeatherSettingsUsecase.execute())
        return settings
    }

    private fun getDashboardWidgets(dashboardUUID: UUID): List<DashboardWidgetType> {
        val dashboardWidgets = widgetRepository.findByDashboardUUID(dashboardUUID)
        return dashboardWidgets.map { it.widgetType }
    }

}
