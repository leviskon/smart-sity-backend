package ru.smart.permissions.usecase

import org.springframework.stereotype.Service
import ru.smart.permissions.entities.policy.Policy

@Service
class GetPolicyUseCase(globalPolicyProvider: GlobalPolicyProvider) {

    @Throws(IllegalArgumentException::class)
    fun execute(policySetTarget: String, policyTarget: String): Policy =
        cachedPolicyForTarget[policySetTarget]?.get(policyTarget)
            ?: throw IllegalArgumentException("No policy $policySetTarget.$policyTarget")


    private val cachedPolicyForTarget: Map<String /*policySet*/, Map<String /*policy*/, Policy>> =
        globalPolicyProvider.globalPolicy.sets
            .map { policySet ->
                val policies = policySet.policies.map { policy ->
                    policy.target to policy
                }

                policySet.target to policies.toMap()
            }
            .toMap()
}
