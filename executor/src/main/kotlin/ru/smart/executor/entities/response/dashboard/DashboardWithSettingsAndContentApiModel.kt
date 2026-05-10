package ru.smart.executor.entities.response.dashboard

import ru.smart.common.entities.DashboardSettingTypeEnum
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.common.entities.FileTypeEnum
import ru.smart.executor.entities.response.setting.SettingApiModel
import ru.smart.executor.entities.response.video.VideoApiModel
import java.util.*

data class DashboardWithSettingsAndContentApiModel(
    val dashboardName: String,
    val dashboardType: DashboardTypeEnum,
    val settingType: DashboardSettingTypeEnum,
    val settingName: String,
    val settingValue: String,
    val fileUUID: UUID,
    val fileType: FileTypeEnum,
    val viewFullscreen: Boolean

)
