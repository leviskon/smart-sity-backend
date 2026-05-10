package ru.smart.identifier.services

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.identifier.dataproviders.postgres.entities.RefreshToken
import ru.smart.identifier.dataproviders.postgres.entities.SmartUser
import ru.smart.identifier.dataproviders.postgres.repository.RefreshTokenRepository
import ru.smart.identifier.grpc.gen.AuthUserResponse
import ru.smart.jwt.authentication.JwtConstants
import java.sql.Timestamp
import java.util.*
import javax.validation.constraints.NotNull

@Service
class JWTService(
    private val refreshTokenRepository: RefreshTokenRepository,
    @Value("\${mobile.jwt.token-sign-key}")    private val tokenSignKey: String,
    @Value("\${mobile.jwt.token-exp-seconds}") private val tokenExpSeconds: Int,
    @Value("\${mobile.jwt.refresh-exp-days}")  private val refreshExpDays: Int
) {

    fun getAuthTokens(@NotNull user: SmartUser): AuthUserResponse {
        val accessToken = createAccessToken(user)
        val refreshTokenUUID = createRefreshTokenUUID()
        saveRefreshToken(user, refreshTokenUUID)
        return AuthUserResponse
            .newBuilder()
            .setAccessToken(accessToken)
            .setRefreshToken(refreshTokenUUID)
            .setExpiresSeconds(tokenExpSeconds)
            .setTokenType(JwtConstants.BEARER)
            .setUserUUID(user.userUUID.toString())
            .build()
    }

    fun getNewAccessToken(@NotNull refreshToken: RefreshToken): AuthUserResponse {
        val user = refreshToken.user
        val accessToken = createAccessToken(user)
        return AuthUserResponse
            .newBuilder()
            .setAccessToken(accessToken)
            .setRefreshToken(refreshToken.token)
            .setExpiresSeconds(tokenExpSeconds)
            .setTokenType(JwtConstants.BEARER)
            .setUserUUID(user.userUUID.toString())
            .build()
    }

    private fun saveRefreshToken(user: SmartUser, refreshToken: String) {
        val refreshTokenModel = RefreshToken(
            token = refreshToken,
            isExpired = false,
            expiredAt = Timestamp(DateTime.now().plusDays(refreshExpDays).millis),
            user = user
        )
        refreshTokenModel.created = Timestamp(DateTime.now().millis)
        refreshTokenModel.updated = Timestamp(DateTime.now().millis)
        refreshTokenRepository.save(refreshTokenModel)
    }

    private fun createAccessToken(user: SmartUser): String {
        val currentTime = DateTime()

        return Jwts.builder()
            .setId(UUID.randomUUID().toString())
            .setExpiration(currentTime.plusSeconds(tokenExpSeconds).toDate())
            .addClaims(createAccessTokenClaims(user))
            .signWith(SignatureAlgorithm.HS256, tokenSignKey.toByteArray())
            .compact()
    }

    private fun createRefreshTokenUUID(): String {
        return UUID.randomUUID().toString()
    }

    private fun createAccessTokenClaims(user: SmartUser): Map<String, Any> {
        val claims = HashMap<String, Any>()
        claims["groupName"] = user.groupName
        claims["userEmail"] = user.userEmail
        claims["userName"] = user.userName
        claims["userUUID"] = user.userUUID
        return claims
    }

}
