package ru.smart.executor.entities.request.group

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateGroupApiRequest(

    @Schema(description = "Content group name Size(max = 255)", required = true)
    @field:NotBlank
    @field:Size(max = 255)
    var groupName: String,

    @Schema(description = "Content group description Size(max = 4000)", required = false)
    @field:Size(max = 4000)
    var groupDescription: String?,
) {
    init {
        groupName = groupName.trim()
        groupDescription = groupDescription?.takeIf { it.isNotBlank() }?.trim()
    }
}