package ru.smart.executor.entities.request.auth

import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

data class RemindUsernameRequest(
    @field:NotNull
    @field:NotBlank
    @field:Size(max = 64)
    val email: String
)
