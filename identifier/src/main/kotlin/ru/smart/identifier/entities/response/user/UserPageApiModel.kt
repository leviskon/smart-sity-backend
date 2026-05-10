package ru.smart.identifier.entities.response.user

data class UserPageApiModel(
    val items: Map<String, UserApiModel>,
    val ids: List<String>,
    val total: Int,
    val pageLimit: Int,
    val page: Int
)
