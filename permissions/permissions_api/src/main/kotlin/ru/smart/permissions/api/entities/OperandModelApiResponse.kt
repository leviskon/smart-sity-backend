package ru.smart.permissions.api.entities

data class OperandModelApiResponse(
    val uuid: String,
    val conditionUUID: String,
    val value: String,
    val type: String
)
