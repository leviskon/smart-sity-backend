package ru.smart.identifier.entities.request.auth

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import ru.smart.identifier.util.validation.ValidationConstants
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

/**
 * {
 *    "userPhone": "string"
 *    "userEmail": "string",
 *    "password": "string"
 * }
 *
 * Авторизация пользователя по userEmail и userPhone
 * @date 22.06.2022
 * @author Savoskin
 *
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class PasswordAuthRequest(

    @field:Size(max = 30)
    @JsonProperty("userEmail")
    val userEmail: String?,

    @field:Size(max = 30)
    @JsonProperty("userPhone")
    val userPhone: String?,

    @field:NotNull
    @field:NotBlank
    @field:Size(max = ValidationConstants.PASSWORD_MAX_LENGTH)
    @JsonProperty("password")
    val password: String
)
