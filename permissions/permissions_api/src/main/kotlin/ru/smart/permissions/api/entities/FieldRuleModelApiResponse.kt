package ru.smart.permissions.api.entities

data class FieldRuleModelApiResponse(
    val uuid: String,
    val fieldPolicyUUID: String,
    val effect: String,
    val target: String,
    val conditions: List<ConditionModelApiResponse>,
    val obligation: String,
    val advice: String
)
