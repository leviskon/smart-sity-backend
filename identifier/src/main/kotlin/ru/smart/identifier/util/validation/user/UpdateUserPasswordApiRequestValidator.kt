package ru.smart.identifier.util.validation.user

import ru.smart.common.AbstractValidator
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.BaseMessage
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.identifier.entities.request.user.UpdateUserPasswordApiRequest

internal class UpdateUserPasswordApiRequestValidator constructor(
    private val translationService: TranslationService
) : AbstractValidator<UpdateUserPasswordApiRequest>() {

    override fun validateRequest(request: UpdateUserPasswordApiRequest) {
        val validateMessageList = ArrayList<BaseMessage>()
        if (request.newPassword != request.confirmNewPassword) {
            validateMessageList.add(
                FieldValidationMessage(
                    ApiErrorType.VALIDATION,
                    translationService.translate("validation.passwordconfirm.not.equal"),
                    "confirmNewPassword"
                )
            )
        }
        if (validateMessageList.isNotEmpty()) {
            throw ValidationFieldException(
                translationService.translate("validation.user.change.password"),
                validateMessageList
            )
        }
    }
}
