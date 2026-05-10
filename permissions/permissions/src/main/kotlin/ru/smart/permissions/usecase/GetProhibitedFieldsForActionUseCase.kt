package ru.smart.permissions.usecase

import org.springframework.stereotype.Service
import ru.smart.permissions.entities.PermissionDeniedException
import ru.smart.permissions.entities.PermissionExecutionContext
import ru.smart.permissions.entities.context.PermissionContext
import ru.smart.permissions.entities.context.extractFieldValues
import ru.smart.permissions.entities.policy.Field
import ru.smart.permissions.entities.policy.isAnyRulePermitted


@Service
class GetProhibitedFieldsForActionUseCase(
    private val getPolicyUseCase: GetPolicyUseCase,
    private val assertPermissionUseCase: AssertPermissionUseCase
) {

    @Throws(IllegalArgumentException::class, PermissionDeniedException::class)
    fun execute(entity: String, action: String, context: PermissionContext): List<String> {
        assertPermissionUseCase.execute(entity, action, context)

        val policy = getPolicyUseCase.execute(entity, action)

        val entityFieldValues = context.entityPermissionObjects.extractFieldValues()

        val environmentFieldValues = context.environmentPermissionObjects.extractFieldValues()

        val executionContext = PermissionExecutionContext(
            policySet = entity,
            policy = action,
            entityFieldValues = entityFieldValues,
            environmentFieldValues = environmentFieldValues
        )

        return policy.fieldPolicy.fields.mapNotNull { it.extractField(executionContext) }
    }

    private fun Field.extractField(executionContext: PermissionExecutionContext): String? {
        val isPermittedByAnyRule = rules.isAnyRulePermitted(executionContext)
        return if (isPermittedByAnyRule) null else field
    }
}

