package ru.smart.identifier.entities.request.auth

import com.fasterxml.jackson.annotation.JsonProperty
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

data class ConfirmRegisterMobileRequest(

    @field:NotNull
    @field:NotBlank
    @field:Size(max = 255)
    @JsonProperty("userPhone")
    val userPhone: String,

    @field:NotNull
    @field:NotBlank
    @field:Size(max = 255)
    @JsonProperty("userCode")
    val userCode: String

)
