package ru.smart.permissions.entities.context

sealed class PermissionObject {
    abstract val name: String
    abstract val fields: List<FieldWithValue>

    data class Entity(
        override val name: String,
        override val fields: List<FieldWithValue> = emptyList()
    ) : PermissionObject() {

        constructor(name: String, field: FieldWithValue) : this(name, listOf(field))

        constructor(name: String, vararg fields: FieldWithValue) : this(name, fields.toList())

        companion object {
            val empty = Entity("", emptyList())
        }
    }

    data class Environment(
        override val name: String,
        override val fields: List<FieldWithValue>
    ) : PermissionObject() {

        constructor(name: String, field: FieldWithValue) : this(name, listOf(field))

        constructor(name: String, vararg fields: FieldWithValue) : this(name, fields.toList())

        companion object {
            val empty = Environment("", emptyList())
        }
    }
}


/// region Builder

internal fun List<PermissionObject>.extractFieldValues(): Map<String, String> =
    this.map(PermissionObject::toFlatValues)
        .flatten()
        .toMap()

private fun PermissionObject.toFlatValues() = fields.map { "$name.${it.name}" to it.value }

/// endregion
