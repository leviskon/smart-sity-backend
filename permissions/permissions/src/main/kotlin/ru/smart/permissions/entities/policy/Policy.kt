package ru.smart.permissions.entities.policy

import ru.smart.permissions.PolicyDslMarker

@PolicyDslMarker
data class Policy(
    val target: String,
    val rules: List<Rule> = mutableListOf()
) {
    var fieldPolicy: FieldPolicy = FieldPolicy()
        internal set

    internal fun addRule(rule: Rule) = (rules as MutableList).add(rule)
}
