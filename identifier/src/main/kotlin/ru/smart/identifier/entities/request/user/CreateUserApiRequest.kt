package ru.smart.identifier.entities.request.user

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.identity.UserGroupEnum
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.Email
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Pattern
import javax.validation.constraints.Size

data class CreateUserApiRequest(

    @Schema(description = "User name", required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.User.USER_NAME_MAX_LENGTH)
    val userName: String,

    @Schema(description = "User phone", required = true)
    @field:Size(max = ApiModelConstants.User.PHONE_MAX_LENGTH)
    var userPhone: String? = null,

    @Schema(description = "Email", required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.User.EMAIL_MAX_LENGTH)
    @field:Email
    val userEmail: String,

    @Schema(description = "User full name", required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.User.FULL_NAME_MAX_LENGTH)
    val fullName: String,

    @Schema(description = "Password", required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.User.PASSWORD_MAX_LENGTH, min = ApiModelConstants.User.PASSWORD_MIN_LENGTH)
    val password: String,

    @Schema(description = "Group name", required = true)
    @field:NotNull
    val groupName: UserGroupEnum,

    @Schema(description = "Client UUID", example = ApiModelConstants.UUID_EXAMPLE)
    @field:Pattern(regexp = ApiModelConstants.UUID_REGEX)
    val clientUUID: String? = null

)
