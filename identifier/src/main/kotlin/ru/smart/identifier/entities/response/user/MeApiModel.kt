package ru.smart.identifier.entities.response.user

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.identity.UserGroupEnum
import java.util.*

@JsonIgnoreProperties(ignoreUnknown = true)
data class MeApiModel(
    @Schema(description = "Current user UUID", required = true)
    val userUUID: UUID,

    @Schema(description = "User image UUID")
    val userAvatarUUID: UUID? = null,

    @Schema(description = "Current user userName", required = true)
    val userName: String,

    @Schema(description = "Current user group name", required = true)
    val groupName: UserGroupEnum,

    @Schema(description = "Current user user phone")
    val userPhone: String? = null,

    @Schema(description = "Current user email", required = true)
    val email: String,

    @Schema(description = "Current user full name")
    val fullName: String?
)