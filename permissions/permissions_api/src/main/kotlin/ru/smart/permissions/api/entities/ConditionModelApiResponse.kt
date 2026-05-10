package ru.smart.permissions.api.entities

data class ConditionModelApiResponse (
    val uuid: String,
    val ruleUUID: String,
    val operandLeft: OperandModelApiResponse,
    val operandRight: OperandModelApiResponse,
    val compareType : String,
    val advice: String // TODO: нужна ли?
)
