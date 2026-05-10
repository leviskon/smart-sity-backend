package ru.smart.permissions.api.entities

data class PolicyModelApiResponse (

    val uuid: String,
    val policySetUUID: String,
    val target: String,
    val rules: List<RuleModelApiResponse>,
    val fields: List<FieldPolicyModelApiResponse>,
    val ruleCombineAlgorithm : String,
    val obligation: String,
    val advice: String
)
