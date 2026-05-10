package ru.smart.identifier.entities.request.auth

import com.fasterxml.jackson.annotation.JsonProperty
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

data class LogoutRequest(
    @field:NotNull
    @field:NotBlank
    @field:Size(max = 512)
    @JsonProperty("accessToken")
    val accessToken: String
) {
    override fun toString(): String {
        return "" //"LogoutRequest(accessToken='$accessToken')"
    }
}
