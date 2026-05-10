package ru.smart.identifier.entities.request.auth

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import ru.smart.identifier.util.validation.ValidationConstants
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

/**
 * {
 *    "dashboardName": "string",
 *    "dashboardPassword": "string"
 * }
 *
 * @date 12.12.2023
 * @author Savoskin
 *
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class PasswordDashboardAuthRequest(

    @field:Size(max = 30)
    @JsonProperty("dashboardCode")
    val dashboardCode: String,

    @field:NotNull
    @field:NotBlank
    @field:Size(max = ValidationConstants.PASSWORD_MAX_LENGTH)
    @JsonProperty("dashboardPassword")
    val dashboardPassword: String
)
