package ru.smart.identifier.usecases

import com.google.protobuf.Empty
import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.*
import ru.smart.common.rpc.toCauseInfo
import ru.smart.identifier.dataproviders.postgres.repository.TokenResetPasswordRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.usecases.user.CreateTokenUsecase
import ru.smart.mailer.MailClient
import ru.smart.mailer.exceptions.MailClientException

@Service
class ResetPasswordUsecase constructor(
    private val userRepository: UserRepository,
    private val emailClient: MailClient,
    private val createTokenUsecase: CreateTokenUsecase,
    private val translationService: TranslationService,
    private val tokenResetPasswordRepository: TokenResetPasswordRepository
) {

    @Value("\${mail.email}")
    val systemEmail: String = ""

    @Value("\${mail.password}")
    val systemPassword: String = ""

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(userEmail: String): Empty {

        LOG.info("Execute ResetPasswordUseCase. email: $userEmail")

        val userOptional = userRepository.findByUserEmailAndUserDeletedFalse(userEmail)
        if (!userOptional.isPresent) {
            LOG.warn("user was not found by email $userEmail")
            throw SmartNotFoundException(translationService.translate("validation.user.not.found.by.email", userEmail))
        }

        val user = userOptional.get()
        if (user.userBlocked) {
            throw SmartNotFoundException(translationService.translate("validation.user.not.found.by.email", userEmail))
        }

        val token = createTokenUsecase.execute(userEmail)

        //val userMailSenderOptional = userRepository.findByUserName("smart-noreply")
        //if (!userMailSenderOptional.isPresent) {
        //    throw SmartValidationException(
        //        message = translationService.translate("validation.user.registry"),
        //        fieldValidationDetails = listOf(
        //            ExceptionFieldValidationDetail(
        //                fieldName = "userMailSender",
        //                message = translationService.translate("validation.user.mail.sender.not.found")
        //            )
        //        )
        //    )
        //}
        //val userMailSender = userMailSenderOptional.get()
        try {
            emailClient.sendHtmlToEmail(
                systemEmail,
                systemPassword,
                token.userEmail!!,
                translationService.translate("label.reset.password.message", token.token),
                translationService.translate("label.user.reset.pass")
            )

            tokenResetPasswordRepository.save(token)
            LOG.info("Password reset email successfully sent to: $userEmail")

            return Empty.getDefaultInstance()
        } catch (ex: MailClientException) {
            LOG.error("Failed to send password reset email to: $userEmail. Reason: ${ex.message}", ex)
            throw SmartBadRequestException(
                translationService.translate("validation.user.send.email.failed")
            )
        } catch (ex: Exception) {
            LOG.error("Unexpected error during password reset process for email: $userEmail. Exception message: ${ex.message}", ex)
            throw SmartInternalErrorException(
                translationService.translate("error.auth.password.internal"),
                ex.toCauseInfo()
            )
        }
    }
}
