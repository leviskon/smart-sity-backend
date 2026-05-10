package ru.smart.executor.util.validation.solution

import ru.smart.common.AbstractValidator
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.BaseMessage
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.executor.entities.request.solution.UpdateSolutionApiRequest
import ru.smart.executor.entities.request.solution.UpsertSolutionScreenApiRequest

internal class UpdateSolutionRequestValidation(
    private val translationService: TranslationService
) : AbstractValidator<UpdateSolutionApiRequest>() {

    override fun validateRequest(request: UpdateSolutionApiRequest) {
        val messages = mutableListOf<BaseMessage>()

        validateScreenDuplicatesMessage(request.solutionScreens)?.let{ message -> messages += message }
        validateWidgetDuplicatesMessage(request.solutionScreens)?.let{ message -> messages += message }

        if (messages.isNotEmpty()) {
            throw ValidationFieldException(
                translationService.translate("validation.custom.error"),
                messages
            )
        }
    }

    private fun validateScreenDuplicatesMessage(
        solutionScreens: List<UpsertSolutionScreenApiRequest>
    ): FieldValidationMessage? {
        return solutionScreens
            .mapNotNull { it.screenUUID }
            .duplicates()
            .takeIf { it.isNotEmpty() }
            ?.let { duplicates ->
                FieldValidationMessage(
                    ApiErrorType.BAD_REQUEST,
                    translationService.translate(
                        "validation.screen.duplicate.uuids",
                        duplicates.joinToString(", ")
                    ),
                    ""
                )
            }
    }

    private fun validateWidgetDuplicatesMessage(
        solutionScreens: List<UpsertSolutionScreenApiRequest>
    ): FieldValidationMessage? {
        return solutionScreens
            .flatMap { it.screenWidgets }
            .mapNotNull { it.screenWidgetUUID }
            .duplicates()
            .takeIf { it.isNotEmpty() }
            ?.let { duplicates ->
                FieldValidationMessage(
                    ApiErrorType.BAD_REQUEST,
                    translationService.translate(
                        "validation.widget.duplicate.uuids",
                        duplicates.joinToString(", ")
                    ),
                    "",
                )
            }
    }

    private fun <T> Iterable<T>.duplicates(): Set<T> =
        groupingBy { it }.eachCount().filter { it.value > 1 }.keys
}