package ru.smart.executor.entities.response.dashboard

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.executor.entities.response.setting.SettingApiModel
import ru.smart.executor.entities.response.video.VideoApiModel

data class DashboardSettingsApiModel(

    @Schema(description = "Device uuid", required = true)
    val deviceName: String,

    @Schema(description = "Device type", required = true)
    val deviceType: DashboardTypeEnum,

    @Schema(description = "Device settings", required = true)
    val settings: List<SettingApiModel>,

    @Schema(description = "Device playlists", required = true)
    val playlists: List<DashboardPlaylistApiModel>,

    @Schema(description = "Device videos", required = true)
    val videos: List<VideoApiModel>,

    @Schema(description = "Device widgets", required = true)
    val widgets: List<DashboardWidgetType>

)

