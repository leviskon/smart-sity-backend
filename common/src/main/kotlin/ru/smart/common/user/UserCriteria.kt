package ru.smart.common.user

import ru.smart.common.SortedModel

data class UserCriteria(
    val userUUID: String? = null,
    val userName: String? = null,
    val userEmail: String? = null,
    val fullName: String? = null,
    val userStatus: String? = null,
    val groupName: String? = null,
    val search: String? = null,
    val sort: List<SortedModel> = emptyList()
)

