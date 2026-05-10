package ru.smart.executor.entities.request.content

import io.swagger.v3.oas.annotations.media.Schema
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

data class CreateFavoriteApiRequest (

    @Schema(description = "Content UUID", required = true)
    @field:NotNull
    @field:Size(max = 255)
    val contentUUID: String,

    @Schema(description = "Favorite user UUID", required = true)
    @field:NotNull
    @field:Size(max = 255)
    val favoriteUserUUID: String

)