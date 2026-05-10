package ru.smart.identifier.usecases

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartUnauthorizedException
import ru.smart.common.TranslationService
import ru.smart.identifier.dataproviders.postgres.repository.RefreshTokenRepository
import ru.smart.identifier.grpc.gen.AuthUserResponse
import ru.smart.identifier.services.JWTService

@Service
class RefreshTokenAuthUsecase (
    private val refreshTokenRepository: RefreshTokenRepository,
    private val translationService: TranslationService,
    private val jwtService: JWTService
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(refreshToken: String): AuthUserResponse {

        LOG.info("Execute RefreshTokenAuthUseCase. refreshToken: $refreshToken")

        val token = refreshTokenRepository.findByToken(refreshToken)
            ?: throw SmartUnauthorizedException(translationService.translate("error.auth.refreshtoken.getting"))

        if (token.isExpired) {
            throw SmartUnauthorizedException(translationService.translate("error.auth.refreshtoken.expired"))
        }
        if (DateTime.now().isAfter(token.expiredAt!!.time)) {
            token.isExpired = true
            refreshTokenRepository.save(token)
            throw SmartUnauthorizedException(translationService.translate("error.auth.refreshtoken.expired"))
        }
        return jwtService.getNewAccessToken(token)
    }
}
