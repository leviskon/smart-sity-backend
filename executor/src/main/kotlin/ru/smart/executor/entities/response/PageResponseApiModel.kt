package ru.smart.executor.entities.response

import io.swagger.v3.oas.annotations.media.Schema

data class PageResponseApiModel<T>(

    @Schema(description = "Data items of page", required = true)
    val items: List<T>,

    @Schema(description = "Total items in database", required = true)
    val totalSize: Long,

    @Schema(description = "Total items on page", required = true)
    val pageSize: Int,

    @Schema(description = "Total number of pages", required = true)
    val pageCount: Int,

    @Schema(description = "Current page", required = true)
    val page: Int,

)