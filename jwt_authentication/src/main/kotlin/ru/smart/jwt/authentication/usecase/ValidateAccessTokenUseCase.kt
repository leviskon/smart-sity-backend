package ru.smart.jwt.authentication.usecase

import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.MalformedJwtException
import io.jsonwebtoken.SignatureException
import io.jsonwebtoken.impl.DefaultClaims
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartUnauthorizedException
import org.apache.logging.log4j.LogManager

@Service
class ValidateAccessTokenUseCase(
    @Value("\${mobile.jwt.token-sign-key}") tokenSignKey: String
) {
    private val LOG = LogManager.getLogger(this::class.java)
    private val parser = Jwts.parser().setSigningKey(tokenSignKey.toByteArray())

    @Throws(ExpiredJwtException::class, SmartException::class)
    fun execute(token: String): DefaultClaims {
        return try {
            parser.parse(token).body as DefaultClaims
        } catch (e: ExpiredJwtException) {
            LOG.info(
                "the specified JWT is a Claims JWT and the Claims has an expiration time " +
                    "before the time this method is invoked", e
            )
            throw e
        } catch (e: MalformedJwtException) {
            LOG.info("the specified JWT was incorrectly constructed (and therefore invalid). Invalid", e)
            throw SmartUnauthorizedException("Auth accesstoken invalid: Invalid token")
        } catch (e: SignatureException) {
            LOG.info("JWS signature was discovered, but could not be verified. " +
                    "JWTs that fail signature validation should not be trusted and should be discarded", e
            )
            throw SmartUnauthorizedException("Auth accesstoken invalid: Signature is invalid")
        } catch (e: IllegalArgumentException) {
            LOG.info("token is null or empty or only whitespace $token", e)
            throw SmartUnauthorizedException("Auth accesstoken invalid: Invalid token")
        } catch (e: TypeCastException) {
            throw SmartUnauthorizedException("Auth accesstoken invalid: Invalid token")
        }
    }
}
