package ru.smart.permissions.api.entities

data class FieldPolicyModelApiResponse(
    val uuid: String,
    val advice: String,
    val policyUUID: String,
    val obligation: String,
    val fieldRules: List<FieldRuleModelApiResponse>,
    val field: String
)
