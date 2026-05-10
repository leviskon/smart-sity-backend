package ru.smart.identifier.entities.response.auth

import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull

data class LogoutResponse(

        @field:NotNull
        @field:NotBlank
        val result: String
) {
        override fun toString(): String {
                return "LogoutResponse(result='$result')"
        }
}
