package ru.smart.identifier.entities.response.user

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.identity.UserGroupEnum
import ru.smart.identifier.entities.response.company.ClientApiModel
import java.util.*

data class UsersPageApiModel(
    @JsonProperty(value = "uuid")
    @Schema(description = "User uuid", required = true)
    val userUUID: String,

    @Schema(description = "User avatar file UUID")
    val userAvatarUUID: UUID?,

    @Schema(description = "User name", required = true)
    val userName: String,

    @Schema(description = "User phone", required = true)
    val userPhone: String?,

    @JsonProperty(value = "email")
    @Schema(description = "User email", required = true)
    val userEmail: String?,

    @Schema(description = "User full fullName", required = false)
    val fullName: String?,

    @Schema(description = "Group of user", required = false)
    val groupName: UserGroupEnum,

    @Schema(description = "User blocked", required = false)
    val userBlocked: Boolean = false,

    @Schema(description = "Comment on change status", required = false)
    val commentOnChange: String? = null,

    @Schema(description = "Payload")
    var userPayload: String? = null,

    @Schema(description = "ClientApiModel", required = false)
    var client: ClientApiModel? = null
)