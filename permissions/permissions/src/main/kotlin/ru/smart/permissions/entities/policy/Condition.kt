package ru.smart.permissions.entities.policy

import ru.smart.permissions.ConditionDslMarker
import ru.smart.permissions.entities.PermissionExecutionContext

@ConditionDslMarker
data class Condition(
    val left: Arg,
    val type: Type,
    val right: Arg
) {
    enum class Type {
        EQUALS,
        IN
    }
}

internal fun Condition.isPermitted(executionContext: PermissionExecutionContext): Boolean =
    when (type) {
        Condition.Type.EQUALS -> left.extractValue(executionContext) == right.extractValue(executionContext)
        Condition.Type.IN -> right.value.split(Arg.INSIDE_SEPARATOR).contains(left.extractValue(executionContext))
    }
