package ru.smart.executor.validators.date

import org.springframework.stereotype.Component
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.common.api.entities.ApiModelConstants
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.jvm.Throws

//TODO move ru.smart.executor.util.validation.RequestValidator
@Component
class DatesValidator(
    private val translationService: TranslationService
) {

    @Throws(SmartValidationException::class)
    fun validateEndDateMoreWhenStartDate(
        startDateTime: LocalDate?,
        endDateTime: LocalDate?,
        fieldName: String,
    ) {
        endDateTime?.let { end ->
            startDateTime?.let { start ->
                if (end.isBefore(start)) {
                    val isEqual = end.isEqual(start)
                    throw SmartValidationException(
                        translationService.translate(
                            "validation.content.invalid.by.end.date", end
                                .format(DateTimeFormatter.ofPattern(ApiModelConstants.DATE_FORMAT))),
                        listOf(
                            ExceptionFieldValidationDetail(
                                fieldName,
                                translationService.translate("validation.content.invalid.end.date"))
                        )
                    )
                }
            }
        }
    }

}