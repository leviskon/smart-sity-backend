package ru.smart.permissions.entities.policy

import ru.smart.permissions.FieldDslMarker

@FieldDslMarker
data class Field internal constructor(
    val field: String,
    val rules: List<Rule> = mutableListOf()
) {
    internal fun addRule(rule: Rule) = (rules as MutableList).add(rule)
}
