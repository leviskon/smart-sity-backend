package ru.smart.permissions.entities.context

data class PermissionContext(
    val entityPermissionObjects: List<PermissionObject.Entity>,
    val environmentPermissionObjects: List<PermissionObject.Environment>
) {
    constructor(
        entityPermissionObject: PermissionObject.Entity = PermissionObject.Entity.empty,
        environmentPermissionObject: PermissionObject.Environment = PermissionObject.Environment.empty
    ) : this(listOf(entityPermissionObject), listOf(environmentPermissionObject))

    internal fun isSystemUser(): Boolean = environmentPermissionObjects.any {
        it.name == "User" && it.fields.contains(FieldWithValue.SYSTEM_ROLE)
    }

    companion object
}
