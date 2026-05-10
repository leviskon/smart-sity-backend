package ru.smart.identifier.entities.request.auth

import ru.smart.identifier.util.validation.ValidationConstants
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

data class ChangeResetPasswordRequest(
    @field:NotNull
    @field:NotBlank
    @field:Size(max = 255)
    val token: String,

    @field:NotNull
    @field:NotBlank
    @field:Size(max = ValidationConstants.PASSWORD_MAX_LENGTH)
    val newPassword: String,

    @field:NotNull
    @field:NotBlank
    @field:Size(max = ValidationConstants.PASSWORD_MAX_LENGTH)
    val confirmNewPassword: String)


