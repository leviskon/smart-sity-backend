package ru.smart.identifier.usecases

import com.google.protobuf.Empty
import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.identifier.dataproviders.postgres.repository.RefreshTokenRepository
import java.util.*

@Service
class ExpireAllUserTokensUsecase (
    private val refreshTokenRepository: RefreshTokenRepository
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(userUUID: UUID): Empty {
        LOG.info("ExpireAllUserTokensUseCase. user: $userUUID")
        val refreshTokens = refreshTokenRepository.findAllByUser_UserUUID(userUUID).filter { !it.isExpired }
        if (refreshTokens.isNotEmpty()) {
            refreshTokens.forEach { it.isExpired = true }
            refreshTokenRepository.saveAll(refreshTokens)
        }

        return Empty.getDefaultInstance()
    }
}
