package ru.smart.executor.entities.response.publishedSolution

import java.util.*

data class PublishedScreenApiModel(
    val publishedScreenUUID: UUID,
    val screenPositionX: Double,
    val screenPositionY: Double,
    val screenWidth: Int,
    val screenHeight: Int,
    val screenItem: List<PublishedScreenItemApiModel> = listOf()
)