package ru.smart.executor.entities.response.publishedSolution

import java.util.*

data class PublishedSolutionApiModel(
    val publishedSolutionUUID: UUID,
    val solutionUUID: UUID,
    val dashboardUUID: UUID,
    val solutionWidth: Int,
    val solutionHeight: Int,
    val screens: List<PublishedScreenApiModel> = listOf()
)