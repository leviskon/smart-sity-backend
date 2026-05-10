package ru.smart.identifier.entities.request.user

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.Email
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class ResetMyEmailRequest(
    @Schema(description = "New email to change", required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.User.EMAIL_MAX_LENGTH)
    @field:Email
    val newEmail: String
)