package ru.smart.permissions.entities.policy

import ru.smart.permissions.PolicySetDslMarker

@PolicySetDslMarker
data class PolicySet(
    val target: String,
    val policies: List<Policy> = mutableListOf()
) {
    internal fun addPolicy(policy: Policy) = (policies as MutableList).add(policy)
}
