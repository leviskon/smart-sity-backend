package ru.smart.common.api.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema

@JsonIgnoreProperties(ignoreUnknown = true)
data class ExtendedEnumApiModel<T>(

    @Schema(description = "Enum api model")
    val enum: EnumApiModel<T>,

    @Schema(description = "Title of enum model")
    val title: String

)