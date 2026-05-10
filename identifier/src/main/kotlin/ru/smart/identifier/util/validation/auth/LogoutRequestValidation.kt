package ru.smart.identifier.util.validation.auth

import ru.smart.common.AbstractValidator
import ru.smart.identifier.entities.request.auth.LogoutRequest

internal object LogoutRequestValidation : AbstractValidator<LogoutRequest>() {

    override fun validateRequest(request: LogoutRequest) {
        if (request.accessToken.isBlank()) {
            failure("LogoutRequest", request.toString(), request.accessToken)
        }
    }
}

