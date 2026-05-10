package ru.smart.identifier.usecases

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartUnauthorizedException
import ru.smart.common.TranslationService
import ru.smart.identifier.dataproviders.postgres.repository.TokenResetPasswordRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.jwt.authentication.UserAuthModel
import java.sql.Timestamp
import java.util.*

@Service
class ChangePasswordByTokenUsecase(
    private val passwordEncoder: PasswordEncoder,
    private val tokenResetPasswordRepository: TokenResetPasswordRepository,
    private val userRepository: UserRepository,
    private val expireAllUserTokensUsecase: ExpireAllUserTokensUsecase,
    private val translationService: TranslationService
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(token: String, password: String): UserAuthModel {

        LOG.info("Execute ChangePasswordByTokenUsecase")

        //return Context.current().withValue(
        //    MetadataConstants.IDENTITY_CTX_KEY,
        //    IdentityContext(Initiator.SYSTEM, Initiator.SYSTEM)
        //).call {

            val currentTime = DateTime.now()
            val resetToken = tokenResetPasswordRepository.findDistinctFirstByTokenAndExpiredAtIsAfterOrderByCreatedDesc(
                token,
                Timestamp(currentTime.millis)
            ) ?: throw SmartUnauthorizedException(translationService.translate("validation.auth.cannot.find.token"))

            if (resetToken.isExpired) {
                throw SmartUnauthorizedException(translationService.translate("validation.auth.token.is.expired"))
            }
            val resetTokenEmail = resetToken.userEmail

            val user = userRepository.findByUserEmailAndUserDeletedFalse(resetTokenEmail!!)
                .orElseThrow {
                    SmartNotFoundException(
                        translationService.translate("validation.user.not.found.by.email", resetTokenEmail)
                    )
                }

            if (user.userBlocked) {
                throw SmartUnauthorizedException(
                    translationService.translate(
                        "error.auth.invalid.credentials",
                        translationService.translate("error.auth.invalid.credentials.detailed")
                    )
                )
            }

            user.password = passwordEncoder.encode(password)
            userRepository.save(user)

            resetToken.isExpired = true
            tokenResetPasswordRepository.save(resetToken)
            expireAllUserTokensUsecase.execute(user.userUUID)

        return UserAuthModel(
                userUUID = user.userUUID.toString(),
                userName = user.userName,
                fullName = user.fullName,
                groupName = user.groupName.name,
                userEmail = user.userEmail
            )
        //}
    }
}
