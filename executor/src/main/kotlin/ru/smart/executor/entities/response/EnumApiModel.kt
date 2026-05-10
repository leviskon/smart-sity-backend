package ru.smart.executor.entities.response

import io.swagger.v3.oas.annotations.media.Schema

data class EnumApiModel<T>(

    @Schema(description = "Enum key", required = true)
    val key: T,

    @Schema(description = "Enum value", required = true)
    val value: String,

)