package ru.smart.executor.entities.request.client

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateClientApiRequest(

    @Schema(description = "Content client name Size(max = 255)", required = true)
    @field:NotBlank
    @field:Size(max = 255)
    var clientName: String,

    @Schema(description = "Content client description Size(max = 4000)", required = false)
    @field:Size(max = 4000)
    var clientDescription: String?,

    @Schema(description = "Is partner client", required = false)
    var isPartner: Boolean,

    ) {
    init {
        clientName = clientName.trim()
        clientDescription = clientDescription?.takeIf { it.isNotBlank() }?.trim()
    }
}