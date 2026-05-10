package ru.smart.jwt.authentication.usecase

import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.impl.DefaultClaims
import org.springframework.context.annotation.Lazy
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.stereotype.Service
import ru.smart.jwt.authentication.UserAuthModel
import ru.smart.common.SmartUnauthorizedException
import ru.smart.permissions.usecase.GetTargetsForGroupUseCase

@Service
@Lazy
class AuthenticateUseCase(
    private val getTargetsForGroupUseCase: GetTargetsForGroupUseCase,
    private val validateAccessTokenUseCase: ValidateAccessTokenUseCase
) {

    fun execute(token: String): UsernamePasswordAuthenticationToken {
        val claims = try {
            validateAccessTokenUseCase.execute(token)
        } catch (e: ExpiredJwtException) {
            throw SmartUnauthorizedException("Auth accessToken invalid: Token is expired")
        }

        val user = claims.toUserAuthModel()

        val authorities = getTargetsForGroupUseCase.execute(user.groupName).map(::SimpleGrantedAuthority)

        return UsernamePasswordAuthenticationToken(user, null, authorities)
    }
}

private object JwtClaimNames {
    const val USERUUID = "userUUID"
    const val USERNAME = "userName"
    const val GROUPNAME = "groupName"
    const val USEREMAIL = "userEmail"
}

private fun DefaultClaims.toUserAuthModel() =
    UserAuthModel(
        userUUID = get(JwtClaimNames.USERUUID, String::class.java),
        userName = get(JwtClaimNames.USERNAME, String::class.java),
        fullName = null,
        groupName = get(JwtClaimNames.GROUPNAME, String::class.java),
        userEmail = get(JwtClaimNames.USEREMAIL, String::class.java)
    )
