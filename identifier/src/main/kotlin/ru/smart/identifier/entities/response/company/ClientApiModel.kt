package ru.smart.identifier.entities.response.company

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import java.util.*

@Deprecated("CompanyApiModel")
@JsonIgnoreProperties(ignoreUnknown = true)
data class ClientApiModel(

    @Schema(description = "Client UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val clientUUID: UUID,

    @Schema(description = "Client name", required = true)
    val clientName: String,

    @Schema(description = "Client description", required = false)
    val clientDescription: String?,

    @Schema(description = "Is partner client", required = true)
    val isPartner: Boolean,

)