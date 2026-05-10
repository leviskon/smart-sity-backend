package ru.smart.permissions.usecase

import org.springframework.stereotype.Service
import ru.smart.permissions.entities.policy.Arg
import ru.smart.permissions.entities.policy.Condition
import ru.smart.permissions.entities.policy.ConstVar
import ru.smart.permissions.entities.policy.EnvironmentVar

@Service
class GetTargetsForGroupUseCase(globalPolicyProvider: GlobalPolicyProvider) {

    fun execute(groupName: String): List<String> {
        return cachedGroupTargets[groupName] ?: emptyList()
    }

    private val cachedGroupTargets: Map<String, List<String>> = run {
        val globalPolicy = globalPolicyProvider.globalPolicy

        val groupTargets = mutableMapOf<String, MutableSet<String>>()

        fun append(groupName: String, target: String) {
            val targets = groupTargets.getOrPut(groupName) { mutableSetOf() }
            targets.add(target)
        }

        fun isGroupEqualsArgs(left: Arg, right: Arg): Boolean {
            return left.value == "User.groupName" && (left is EnvironmentVar) && (right is ConstVar)
        }

        for (policySet in globalPolicy.sets) {
            for (policy in policySet.policies) {
                val target = "${policySet.target}.${policy.target}"

                for (rule in policy.rules) {
                    for (condition in rule.conditions) {
                        @Suppress("UNUSED_VARIABLE")
                        val result = when (condition.type) {
                            Condition.Type.EQUALS -> run {
                                if (isGroupEqualsArgs(condition.left, condition.right)) {
                                    append(condition.right.value, target)
                                }
                                if (isGroupEqualsArgs(condition.right, condition.left)) {
                                    append(condition.left.value, target)
                                }
                            }
                            Condition.Type.IN -> run {
                                if (isGroupEqualsArgs(condition.left, condition.right)) {
                                    for (groupName in condition.right.value.split(",")) {
                                        append(groupName, target)
                                    }
                                }
                            }
                        }

                    }
                }
            }
        }

        return@run groupTargets.map { it.key to it.value.sorted() }.toMap()
    }
}
