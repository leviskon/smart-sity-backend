package ru.smart.executor.entities.response

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.executor.entities.response.content.ContentCounterApiModel
import ru.smart.executor.entities.response.setting.SettingApiModel

@JsonIgnoreProperties(ignoreUnknown = true)
data class MainPageApiModel(

    @Schema(description = "Dashboard content counter", required = true)
    val counter: ContentCounterApiModel,

    @Schema(description = "Weather settings", required = true)
    val weathers: List<SettingApiModel>,

    @Schema(description = "Currency settings", required = true)
    val currencies: List<SettingApiModel>

)