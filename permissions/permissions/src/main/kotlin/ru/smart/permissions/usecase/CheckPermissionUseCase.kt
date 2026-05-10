package ru.smart.permissions.usecase

import org.springframework.stereotype.Service
import ru.smart.permissions.entities.PermissionDeniedException
import ru.smart.permissions.entities.PermissionExecutionContext
import ru.smart.permissions.entities.context.PermissionContext
import ru.smart.permissions.entities.context.extractFieldValues
import ru.smart.permissions.entities.policy.Rule
import ru.smart.permissions.entities.policy.isPermitted

@Service
class CheckPermissionUseCase(
    private val getPolicyUseCase: GetPolicyUseCase
) {

    fun execute(
        entity: String,
        action: String,
        context: PermissionContext
    ): Boolean {
        val policy = getPolicyUseCase.execute(entity, action)

        val entityFieldValues = context.entityPermissionObjects.extractFieldValues()

        val environmentFieldValues = context.environmentPermissionObjects.extractFieldValues()

        val executionContext = PermissionExecutionContext(
            policySet = entity,
            policy = action,
            entityFieldValues = entityFieldValues,
            environmentFieldValues = environmentFieldValues
        )

        return policy.rules.any { it.isNoneConditionPermitted(executionContext) }

    }

    private fun Rule.isNoneConditionPermitted(executionContext: PermissionExecutionContext): Boolean {
        return conditions.none { !it.isPermitted(executionContext) }
    }
}


