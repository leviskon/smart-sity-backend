package ru.smart.executor.entities.request.setting

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardSettingTypeEnum
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class UpdateSettingRequest(

    @Schema(description = "Setting UUID", required = true)
    @field:NotNull
    @field:Size(max = 64)
    val settingUUID: String,

    @Schema(description = "Dashboard UUID", required = true)
    @field:NotNull
    @field:Size(max = 64)
    val dashboardUUID: String,

    @Schema(description = "Setting type", required = true)
    @field:NotNull
    val settingType: DashboardSettingTypeEnum,

    @Schema(description = "Setting name", required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.Setting.SETTING_NAME_MAX_LENGTH)
    val settingName: String,

    @Schema(description = "Setting value", required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.Setting.SETTING_VALUE_MAX_LENGTH)
    val settingValue: String,

)