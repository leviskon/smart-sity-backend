package ru.smart.identifier.entities.request.user

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class UpdateMeApiRequest(
    @Schema(description = "User full name")
    @field:Size(max = ApiModelConstants.User.FULL_NAME_MAX_LENGTH)
    val fullName: String? = null,
)