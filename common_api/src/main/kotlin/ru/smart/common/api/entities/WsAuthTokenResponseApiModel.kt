package ru.smart.common.api.entities

import io.swagger.v3.oas.annotations.media.Schema

data class WsAuthTokenResponseApiModel(
    @Schema(description = "Web socket auth token")
    val token: String
)
