package ru.smart.permissions.api.entities

data class RuleModelApiResponse (

    val uuid: String,
    val policyUUID: String,
    val target: String,
    val effect: String,
    val conditions : List<ConditionModelApiResponse>,
    val obligation: String,
    val advice: String
)
