package ru.smart.permissions.entities.policy

import ru.smart.permissions.RuleDslMarker
import ru.smart.permissions.entities.PermissionExecutionContext

@RuleDslMarker
data class Rule(
    val conditions: List<Condition> = mutableListOf()
) {
    internal fun addCondition(condition: Condition) = (conditions as MutableList).add(condition)
}

internal fun Rule.isAnyConditionPermitted(executionContext: PermissionExecutionContext): Boolean =
    conditions.any { it.isPermitted(executionContext) }

internal fun List<Rule>.isAnyRulePermitted(executionContext: PermissionExecutionContext): Boolean =
    any { it.isAnyConditionPermitted(executionContext) }
