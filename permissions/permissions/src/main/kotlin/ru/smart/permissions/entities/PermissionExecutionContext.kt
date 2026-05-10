package ru.smart.permissions.entities

internal data class PermissionExecutionContext(
    val policySet: String,
    val policy: String,
    val entityFieldValues: Map<String, String>,
    val environmentFieldValues: Map<String, String>
)
