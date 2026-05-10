package ru.smart.identifier.entities.request.auth

import com.fasterxml.jackson.annotation.JsonProperty
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

data class ResetPasswordApiRequest(
    @field:NotNull
    @field:NotBlank
    @field:Size(max = 64)
    @JsonProperty("email")
    val userEmail: String
)

