package ru.smart.common.api.entities

import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import ru.smart.common.grpc.gen.AuthContext
import ru.smart.jwt.authentication.UserAuthModel
import ru.smart.common.grpc.gen.Identity

object CurrentUser {

    fun authenticated(): Boolean {
        val auth = SecurityContextHolder.getContext().authentication
        return auth != null && auth !is AnonymousAuthenticationToken
    }

    fun buildIdentity(): Identity {
        val userAuthModel = UserAuthModel.current

        return Identity.newBuilder()
            .setUserUUID(userAuthModel.userUUID)
            .setGroupName(userAuthModel.groupName)
            .build()
    }

    fun buildIdentityWithAuthContext(authContext: AuthContext): Identity {
        val userAuthModel = UserAuthModel.current

        return Identity.newBuilder()
            .setUserUUID(userAuthModel.userUUID)
            .setGroupName(userAuthModel.groupName)
            .setAuthContext(authContext)
            .build()
    }
}