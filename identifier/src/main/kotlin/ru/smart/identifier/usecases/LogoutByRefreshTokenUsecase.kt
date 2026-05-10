package ru.smart.identifier.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.identifier.dataproviders.postgres.repository.RefreshTokenRepository

@Service
class LogoutByRefreshTokenUsecase(
    private val refreshTokenRepository: RefreshTokenRepository
) {

    private val log = LogManager.getLogger(this::class.java)

    /**
     * @return true if success
     */
    fun execute(token: String) : Boolean {
        val refreshToken = refreshTokenRepository.findByToken(token)

        if (refreshToken == null) {
            log.warn("Refresh token not found")
            return false
        }

        if (refreshToken.isExpired) {
            log.info("Refresh token is already expired: $token")
            return false
        }

        refreshToken.isExpired = true

        refreshTokenRepository.save(refreshToken)

        return true
    }
}
