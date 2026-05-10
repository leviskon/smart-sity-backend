package ru.smart.executor.entities.response.setting

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardSettingTypeEnum

data class SettingApiModel(

    @Schema(description = "Setting type", required = true)
    val settingType: DashboardSettingTypeEnum,

    @Schema(description = "Setting name", required = true)
    val settingName: String,

    @Schema(description = "Setting value", required = true)
    val settingValue: String,

)