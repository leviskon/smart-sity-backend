package ru.smart.identifier.entities.response.auth

import ru.smart.common.identity.UserGroupEnum
import java.util.*

data class AuthResponse (
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresSeconds : Int,
    val userUUID: String,
    val groupName: UserGroupEnum? = null,
    val userEmail: String? = null,
    val userAvatarUUID: UUID? = null,
    val isAzsClient: Boolean = false,
    val userFullName: String? = null
)
