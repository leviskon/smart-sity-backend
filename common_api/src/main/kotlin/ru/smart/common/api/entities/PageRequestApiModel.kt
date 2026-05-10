package ru.smart.common.api.entities

import io.swagger.v3.oas.annotations.media.Schema

/**
 * Параметры страницы в запросе.

 * @date 10.06.2023
 * @author Savoskin
 */
data class PageRequestApiModel(
    @field:Schema(description = "page selected", required = true, example = "1")
    val pageSelected: Int = 1,
    @field:Schema(description = "page size", required = true, example = "25")
    val pageSize: Int = 20
)
