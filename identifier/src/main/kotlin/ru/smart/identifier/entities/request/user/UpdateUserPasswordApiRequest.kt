package ru.smart.identifier.entities.request.user

import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

data class UpdateUserPasswordApiRequest(

    @field:Size(max = 30)
    val oldPassword: String?,

    @field:NotNull
    @field:Size(max = 20, min = 8)
    val newPassword: String,

    @field:NotNull
    @field:Size(max = 20, min = 8)
    val confirmNewPassword: String
)
