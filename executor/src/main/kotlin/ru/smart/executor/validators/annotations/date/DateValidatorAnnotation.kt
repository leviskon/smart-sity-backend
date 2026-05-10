package ru.smart.executor.validators.annotations.date

import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.ConstraintValidator
import javax.validation.ConstraintValidatorContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@Deprecated("ru.smart.common.api.utils.DateValidatorAnnotation")
class DateValidatorAnnotation(
    private val translationService: TranslationService
) : ConstraintValidator<ValidDateFormat, String?> {

    private lateinit var fieldName: String
    private lateinit var dateFormatPattern: String

    override fun initialize(constraintAnnotation: ValidDateFormat?) {
        fieldName = constraintAnnotation?.fieldName ?: "date"
        dateFormatPattern = constraintAnnotation?.dateFormatPattern ?: ApiModelConstants.DATE_ISO_FORMAT
    }

    override fun isValid(value: String?, context: ConstraintValidatorContext?): Boolean {
        if (value.isNullOrEmpty()) {
            return true
        }

        return try {
            val formatter = DateTimeFormatter.ofPattern(dateFormatPattern)
            LocalDate.parse(value, formatter)
            true
        } catch (e: DateTimeParseException) {
            throw ValidationFieldException(
                translationService.translate("validation.custom.error"),
                listOf(
                    FieldValidationMessage(
                        ApiErrorType.VALIDATION,
                        translationService.translate("validation.date.invalid.format", dateFormatPattern),
                        fieldName
                    )
                )
            )
        }
    }
}