package ru.smart.permissions.entities.policy

import ru.smart.permissions.FieldPolicyDslMarker

@FieldPolicyDslMarker
data class FieldPolicy internal constructor(
    val fields: List<Field> = mutableListOf()
) {
    internal fun addField(field: Field) = (fields as MutableList).add(field)
}
