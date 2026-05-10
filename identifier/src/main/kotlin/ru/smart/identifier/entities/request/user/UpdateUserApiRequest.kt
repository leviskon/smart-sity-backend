package ru.smart.identifier.entities.request.user

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.Email
import javax.validation.constraints.Pattern
import javax.validation.constraints.Size

data class UpdateUserApiRequest(

    @Schema(description = "Email", required = true)
    @field:Size(max = ApiModelConstants.User.EMAIL_MAX_LENGTH)
    @field:Email
    val email: String,

    @Schema(description = "User full name")
    @field:Size(max = ApiModelConstants.User.FULL_NAME_MAX_LENGTH)
    val fullName: String? = null,

    @Schema(description = "User phone")
    @field:Size(max = ApiModelConstants.User.PHONE_MAX_LENGTH)
    val userPhone: String? = null,

    @Schema(description = "Comment on change")
    @field:Size(max = ApiModelConstants.User.COMMENT_ON_CHANGE)
    val commentOnChange: String? = null,

    @Schema(description = "User blocked", required = true)
    val userBlocked: Boolean,

    @Schema(description = "Payload")
    val userPayload: String? = null,

    @Schema(description = "Client UUID", example = ApiModelConstants.UUID_EXAMPLE)
    @field:Pattern(regexp = ApiModelConstants.UUID_REGEX)
    val clientUUID: String? = null

)
