package ru.smart.executor.entities.response.setting

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardSettingTypeEnum

data class SettingDetailsApiModel(

    @Schema(description = "Setting UUID", required = true)
    val settingUUID: String,

    @Schema(description = "Dashboard UUID", required = true)
    val dashboardUUID: String,

    @Schema(description = "Setting type", required = true)
    val settingType: DashboardSettingTypeEnum,

    @Schema(description = "Setting name", required = true)
    val settingName: String,

    @Schema(description = "Setting value", required = true)
    val settingValue: String,

)