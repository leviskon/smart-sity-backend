package ru.smart.identifier.usecases.user

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.identifier.dataproviders.postgres.repository.TokenResetPasswordRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.entities.request.user.ChangeMyEmailRequest
import ru.smart.identifier.entities.response.user.MeApiModel
import ru.smart.identifier.usecases.ExpireAllUserTokensUsecase
import ru.smart.identifier.util.toMeApiModel
import java.sql.Timestamp
import javax.transaction.Transactional

@Service
class ChangeMyEmailUsecase(
    private val tokenResetPasswordRepository: TokenResetPasswordRepository,
    private val expireAllUserTokensUsecase: ExpireAllUserTokensUsecase,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val userRepository: UserRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: ChangeMyEmailRequest) : MeApiModel {
        val user = getUserFromContextUsecase.execute()

        logger.info("ChangeMyEmailUsecase executing for user: $user with request: $request")

        val resetToken = tokenResetPasswordRepository
            .findDistinctLastByUserEmailAndUserSmsAndExpiredAtIsAfterOrderByCreatedDesc(
                user.userEmail,
                request.resetCode,
                Timestamp(DateTime.now().millis)
            )  ?: throw SmartValidationException(
                translationService.translate("validation.custom.error"),
                listOf(ExceptionFieldValidationDetail(
                    "resetCode",
                    translationService.translate("validation.auth.cannot.find.token"),
                ))
            )

        if (resetToken.isExpired) {
            throw SmartValidationException(
                translationService.translate("validation.custom.error"),
                listOf(ExceptionFieldValidationDetail(
                    "resetCode",
                    translationService.translate("validation.auth.token.is.expired"),
                ))
            )
        }

        when {
            resetToken.newEmail == null ->
                logger.error("Failed to update email: newEmail is null in reset token for user $user")
            else -> {
                userRepository
                    .findUniqueUserEmailAndDeletedFalse(resetToken.newEmail)
                    .ifPresent {
                        throw SmartBadRequestException(
                            translationService.translate("validation.user.registry.email.already.exist")
                        )
                    }

                user.userEmail = resetToken.newEmail
                userRepository.save(user)
            }
        }

        resetToken.isExpired = true
        tokenResetPasswordRepository.save(resetToken)
        expireAllUserTokensUsecase.execute(user.userUUID)
        return user.toMeApiModel()
    }
}