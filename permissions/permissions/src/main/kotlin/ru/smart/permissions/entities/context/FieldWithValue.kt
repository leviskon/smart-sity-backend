package ru.smart.permissions.entities.context

data class FieldWithValue(
    val name: String,
    val value: String
) {
    companion object {
        internal val SYSTEM_ROLE = FieldWithValue("role", "SYSTEM")
    }
}
