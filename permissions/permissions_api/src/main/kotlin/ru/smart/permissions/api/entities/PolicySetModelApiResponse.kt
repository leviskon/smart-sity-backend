package ru.smart.permissions.api.entities

data class PolicySetModelApiResponse (

    val uuid: String,
    val target: String,
    val policies: List<PolicyModelApiResponse>,
    val policyCombineAlgorithm : String,
    val obligation: String,
    val advice: String
)
