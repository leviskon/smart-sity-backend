package ru.smart.identifier.usecases

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.identifier.dataproviders.postgres.repository.TokenResetPasswordRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.entities.response.auth.AuthResponse
import ru.smart.identifier.services.JWTService
import ru.smart.identifier.util.toApiModel
import java.sql.Timestamp

@Service
class UnblockByTokenUsecase(
    private val jwtService: JWTService,
    private val tokenResetPasswordRepository: TokenResetPasswordRepository,
    private val userRepository: UserRepository,
    private val expireAllUserTokensUsecase: ExpireAllUserTokensUsecase,
    private val translationService: TranslationService
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(resetToken: String): AuthResponse {

        LOG.info("Execute UnblockByTokenUsecase")

        //return Context.current().withValue(
        //    MetadataConstants.IDENTITY_CTX_KEY,
        //    IdentityContext(Initiator.SYSTEM, Initiator.SYSTEM)
        //).call {
            val currentTime = DateTime.now()
            val resetTokenEntity = tokenResetPasswordRepository.findDistinctFirstByTokenAndExpiredAtIsAfterOrderByCreatedDesc(
                resetToken,
                Timestamp(currentTime.millis)
            ) ?: throw ValidationFieldException(
                translationService.translate("validation.custom.error"),
                listOf(
                    FieldValidationMessage(
                        ApiErrorType.VALIDATION,
                        translationService.translate("validation.auth.cannot.find.token"),
                        "resetToken"
                    )
                )
            )

            if (resetTokenEntity.isExpired) {
                throw ValidationFieldException(
                    translationService.translate("validation.custom.error"),
                    listOf(
                        FieldValidationMessage(
                            ApiErrorType.VALIDATION,
                            translationService.translate("validation.auth.token.is.expired"),
                            "resetToken"
                        )
                    )
                )
            }
            val resetTokenEmail = resetTokenEntity.userEmail
            val user = userRepository.findByUserEmailAndUserDeletedFalse(resetTokenEmail!!).get()

            if (!user.userBlocked) {
                throw SmartValidationException(
                    translationService.translate(
                        "validation.user.registry",
                        translationService.translate("validation.user.registry.detailed.already")
                    )
                )
            }

            user.userBlocked = false
            userRepository.save(user)

            resetTokenEntity.isExpired = true
            tokenResetPasswordRepository.save(resetTokenEntity)
            expireAllUserTokensUsecase.execute(user.userUUID)
        return jwtService.getAuthTokens(user).toApiModel()
        //}
    }
}
