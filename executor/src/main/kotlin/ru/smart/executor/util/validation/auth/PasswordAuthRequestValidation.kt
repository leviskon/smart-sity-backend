package ru.smart.executor.util.validation.auth

import ru.smart.common.AbstractValidator
import ru.smart.executor.entities.request.auth.PasswordAuthRequest
import ru.smart.common.api.utils.ApiValidationException

internal object PasswordAuthRequestValidation : AbstractValidator<PasswordAuthRequest>() {

    override fun validateRequest(request: PasswordAuthRequest) {
        if (request.password.isBlank()) {
            failure("PasswordAuthRequest", request.toString(), request.password)
        }
        if (request.userEmail == null && request.userPhone == null) {
            failure("PasswordAuthRequest", request.toString(), "userEmail")
        }
        if (!this.isValid) {
            throw ApiValidationException("PasswordAuthRequest is invalid")
        }
    }

}

