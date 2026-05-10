package ru.smart.common.api.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema

@JsonIgnoreProperties(ignoreUnknown = true)
data class ListApiModel<T>(
    @Schema(description = "List of items", required = true)
    val items: List<T>
)