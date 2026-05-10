package ru.smart.executor.util.validation.schedule

import ru.smart.common.AbstractValidator
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.common.api.utils.toLocalTime
import ru.smart.executor.entities.request.schedule.CreateScheduleModeRequest

class CreateScheduleModeRequestValidator(
    private val translationService: TranslationService
) : AbstractValidator<CreateScheduleModeRequest>() {
    override fun validateRequest(request: CreateScheduleModeRequest) {
        val newStart = request.startTime.toLocalTime()
        val newEnd = request.endTime.toLocalTime()

        val messages = mutableListOf<FieldValidationMessage>()

        if (newEnd.isBefore(newStart)) {
            messages += FieldValidationMessage(
                ApiErrorType.VALIDATION,
                translationService.translate(
                    "validation.schedule.mode.invalid.time.range",
                    "${request.startTime} - ${request.endTime}"
                ),
                "endTime"
            )
        }

        if (messages.isNotEmpty()) {
            throw ValidationFieldException(
                translationService.translate("validation.custom.error"),
                messages
            )
        }
    }
}