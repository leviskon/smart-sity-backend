package ru.smart.executor.util.validation.auth

import ru.smart.executor.entities.request.auth.RefreshAuthRequest
import ru.smart.common.AbstractValidator
import ru.smart.common.api.utils.ApiValidationException

internal object RefreshAuthRequestValidation : AbstractValidator<RefreshAuthRequest>() {

    override fun validateRequest(request: RefreshAuthRequest) {

        if (request.refreshToken.isBlank()) {
            failure("RefreshAuthRequest", request.toString(), request.refreshToken)
        }

        if (!this.isValid) {
            throw ApiValidationException("RefreshAuthRequest is invalid")
        }
    }
}
