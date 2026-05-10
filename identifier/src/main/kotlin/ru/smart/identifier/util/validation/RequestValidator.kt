package ru.smart.identifier.util.validation

import org.springframework.stereotype.Service
import ru.smart.identifier.entities.request.auth.LogoutRequest
import ru.smart.identifier.entities.request.auth.PasswordAuthRequest
import ru.smart.identifier.entities.request.auth.RefreshAuthRequest
import ru.smart.identifier.entities.request.user.UpdateUserPasswordApiRequest
import ru.smart.identifier.util.validation.auth.LogoutRequestValidation
import ru.smart.identifier.util.validation.auth.PasswordAuthRequestValidation
import ru.smart.identifier.util.validation.auth.RefreshAuthRequestValidation
import ru.smart.identifier.util.validation.user.UpdateUserPasswordApiRequestValidator
import ru.smart.common.TranslationService
import ru.smart.identifier.entities.request.auth.ResetPasswordApiRequest
import ru.smart.identifier.util.validation.auth.ResetPasswordRequestValidation

@Service
class RequestValidator(
    private val translationService: TranslationService
) {
    private val updateUserPasswordApiRequestValidator = UpdateUserPasswordApiRequestValidator(translationService)

    fun <T> validate(request: T) {
        when (request) {
            is LogoutRequest -> LogoutRequestValidation.validateRequest(request)
            is PasswordAuthRequest -> PasswordAuthRequestValidation.validateRequest(request)
            is RefreshAuthRequest -> RefreshAuthRequestValidation.validateRequest(request)
            is ResetPasswordApiRequest -> ResetPasswordRequestValidation.validateRequest(request)
            is UpdateUserPasswordApiRequest -> updateUserPasswordApiRequestValidator.validateRequest(request)
        }
    }
}


