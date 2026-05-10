package ru.smart.executor.entities.response.publishedSolution

import java.util.*

data class PublishedScreenItemApiModel(
    val publishedScreenItemUUID: UUID,
    val contentUUID: UUID,
    val fileUUID: UUID,
    val screenItemOrder: Int,
)