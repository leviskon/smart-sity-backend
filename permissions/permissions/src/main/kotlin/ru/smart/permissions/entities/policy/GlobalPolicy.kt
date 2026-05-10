package ru.smart.permissions.entities.policy

import ru.smart.permissions.GlobalPolicyDslMarker

@GlobalPolicyDslMarker
data class GlobalPolicy internal constructor(
    val sets: List<PolicySet> = mutableListOf()
) {

    internal fun addPolicySet(policySet: PolicySet) = (sets as MutableList).add(policySet)

    companion object {
        fun build(vararg policy: GlobalPolicy): GlobalPolicy {
            val joinedPolicies = policy.map { it.sets }.flatten()
            return GlobalPolicy(joinedPolicies)
        }
    }
}
