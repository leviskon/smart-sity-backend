package ru.smart.executor.util.validation

import org.springframework.stereotype.Service
import ru.smart.executor.entities.request.auth.LogoutRequest
import ru.smart.executor.entities.request.auth.PasswordAuthRequest
import ru.smart.executor.entities.request.auth.RefreshAuthRequest
import ru.smart.executor.entities.request.user.UpdateUserPasswordApiRequest
import ru.smart.executor.util.validation.auth.LogoutRequestValidation
import ru.smart.executor.util.validation.auth.PasswordAuthRequestValidation
import ru.smart.executor.util.validation.auth.RefreshAuthRequestValidation
import ru.smart.executor.util.validation.user.UpdateUserPasswordApiRequestValidator
import ru.smart.common.TranslationService
import ru.smart.executor.entities.request.auth.ResetPasswordApiRequest
import ru.smart.executor.entities.request.schedule.CreateScheduleModeRequest
import ru.smart.executor.entities.request.solution.UpdateSolutionApiRequest
import ru.smart.executor.util.validation.auth.ResetPasswordRequestValidation
import ru.smart.executor.util.validation.schedule.CreateScheduleModeRequestValidator
import ru.smart.executor.util.validation.solution.UpdateSolutionRequestValidation

@Service
class RequestValidator(
    private val translationService: TranslationService
) {
    private val updateUserPasswordApiRequestValidator = UpdateUserPasswordApiRequestValidator(translationService)
    private val updateSolutionRequestValidation = UpdateSolutionRequestValidation(translationService)
    private val createScheduleModeRequestValidator = CreateScheduleModeRequestValidator(translationService)

    fun <T> validate(request: T) {
        when (request) {
            is LogoutRequest -> LogoutRequestValidation.validateRequest(request)
            is PasswordAuthRequest -> PasswordAuthRequestValidation.validateRequest(request)
            is RefreshAuthRequest -> RefreshAuthRequestValidation.validateRequest(request)
            is ResetPasswordApiRequest -> ResetPasswordRequestValidation.validateRequest(request)
            is UpdateUserPasswordApiRequest -> updateUserPasswordApiRequestValidator.validateRequest(request)
            is UpdateSolutionApiRequest -> updateSolutionRequestValidation.validateRequest(request)
            is CreateScheduleModeRequest -> createScheduleModeRequestValidator.validateRequest(request)
        }
    }
}


