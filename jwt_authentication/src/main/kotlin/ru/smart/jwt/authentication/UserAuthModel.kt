package ru.smart.jwt.authentication

import org.springframework.security.core.context.SecurityContextHolder

data class UserAuthModel(
    val userUUID: String,
    val userName: String?,
    val fullName: String?,
    val userEmail: String?,
    val groupName: String
) {

    companion object {
        val current: UserAuthModel
            get() = SecurityContextHolder.getContext().authentication.principal as UserAuthModel
    }
}
