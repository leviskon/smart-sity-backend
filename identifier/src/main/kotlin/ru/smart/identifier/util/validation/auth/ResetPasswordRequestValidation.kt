package ru.smart.identifier.util.validation.auth

import ru.smart.common.AbstractValidator
import ru.smart.common.SmartUtil
import ru.smart.common.api.utils.ApiValidationException
import ru.smart.identifier.entities.request.auth.ResetPasswordApiRequest

internal object ResetPasswordRequestValidation : AbstractValidator<ResetPasswordApiRequest>() {

    override fun validateRequest(request: ResetPasswordApiRequest) {
        if (request.userEmail.isBlank() || !SmartUtil.isValidEmail(request.userEmail)) {
            failure("ResetPasswordApiRequest", request.toString(), request.userEmail)
        }
        if (!this.isValid) {
            throw ApiValidationException("ResetPasswordApiRequest is invalid")
        }
    }
}
