package ru.smart.identifier.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartInternalErrorException
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.common.rpc.toCauseInfo
import ru.smart.identifier.dataproviders.postgres.entities.ResetPasswordToken
import ru.smart.identifier.dataproviders.postgres.repository.TokenResetPasswordRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.entities.request.user.ResetMyEmailRequest
import ru.smart.mailer.MailClient
import ru.smart.mailer.exceptions.MailClientException

@Service
class ResetMyEmailUsecase(
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val translationService: TranslationService,
    private val createResetEmailTokenUsecase: CreateResetEmailTokenUsecase,
    private val emailClient: MailClient,
    private val tokenResetPasswordRepository: TokenResetPasswordRepository,
    private val userRepository: UserRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Value("\${mail.email}")
    val systemEmail: String = ""

    @Value("\${mail.password}")
    val systemPassword: String = ""

    private var isCompleted = false

    fun execute(request: ResetMyEmailRequest) {
        val user = getUserFromContextUsecase.execute()

        logger.info("ResetMeEmailUsecase executing for current user: $user with request: $request")

        val newEmail = request.newEmail.trim()
        var token: ResetPasswordToken? = null

        userRepository
            .findUniqueUserEmailAndDeletedFalse(newEmail)
            .ifPresent {
                throw ValidationFieldException(
                    translationService.translate("validation.custom.error"),
                    listOf(
                        FieldValidationMessage(
                            ApiErrorType.VALIDATION,
                            translationService.translate("validation.user.registry.email.already.exist"),
                            "newEmail"
                        )
                    )
                )
            }

        try {
            val randomNumber = (10000..99999).random()
            token = createResetEmailTokenUsecase.execute(newEmail, user.userEmail, randomNumber.toString())
            tokenResetPasswordRepository.save(token)

            emailClient.sendHtmlToEmail(
                systemEmail,
                systemPassword,
                token.newEmail!!,
                translationService.translate("label.reset.email.message", token.userSms!!),
                translationService.translate("label.user.reset.email")
            )

            isCompleted = true

            logger.info("The Reset email command was successfully sent $newEmail")
        } catch (ex: MailClientException) {
            logger.error("Email sending failed while processing reset for email. Exception: MailClientException, message: ${ex.message}", ex)

            throw SmartBadRequestException(
                translationService.translate("validation.user.send.email.failed")
            )
        } catch (ex: Exception) {
            logger.error("Error occurred while processing password reset for email $newEmail.", ex)

            throw SmartInternalErrorException(
                translationService.translate("validation.user.reset.email.internal"),
                ex.toCauseInfo()
            )
        } finally {
            if (!isCompleted && token != null) tokenResetPasswordRepository.delete(token)
        }
    }
}

