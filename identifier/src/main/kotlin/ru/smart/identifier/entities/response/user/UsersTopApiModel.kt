package ru.smart.identifier.entities.response.user

import io.swagger.v3.oas.annotations.media.Schema

data class UsersTopApiModel(

    @Schema(description = "users", required = true)
    val users: List<UserApiModel>
)
