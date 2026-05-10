package ru.smart.identifier.entities.request.user

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Pattern

@JsonIgnoreProperties(ignoreUnknown = true)
data class ChangeMyEmailRequest(
    @Schema(description = "Code to reset current user email", required = true)
    @field:NotBlank
    @field:Pattern(
        regexp = ApiModelConstants.User.EMAIL_RESET_CODE_REGEX,
        message = "{validation.pattern.reset.email.code}"
    )
    val resetCode: String,
)