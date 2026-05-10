package ru.smart.executor.entities.response.group

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import java.util.*

@JsonIgnoreProperties(ignoreUnknown = true)
data class GroupApiModel(

    @Schema(description = "Group UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val groupUUID: UUID,

    @Schema(description = "Group name", required = true)
    val groupName: String,

    @Schema(description = "Group description", required = false)
    val groupDescription: String?

)