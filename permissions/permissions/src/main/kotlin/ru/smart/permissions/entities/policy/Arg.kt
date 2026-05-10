package ru.smart.permissions.entities.policy

import ru.smart.permissions.entities.PermissionExecutionContext

sealed class Arg(val value: String, val name: String) {

    infix fun eq(arg: Arg): Condition =
        Condition(
            left = this,
            type = Condition.Type.EQUALS,
            right = arg
        )

    infix fun eq(arg: String): Condition =
        Condition(
            left = this,
            type = Condition.Type.EQUALS,
            right = ConstVar(arg)
        )

    infix fun inside(arg: Iterable<String>): Condition =
        Condition(
            left = this,
            type = Condition.Type.IN,
            right = ConstVar(arg.joinToString(INSIDE_SEPARATOR))
        )

    override fun toString(): String = "${this::class.simpleName}(value='$value', name='$name')"

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Arg

        if (value != other.value) return false
        if (name != other.name) return false

        return true
    }

    override fun hashCode(): Int {
        var result = javaClass.name.hashCode()
        result = 31 * result + value.hashCode()
        result = 31 * result + name.hashCode()
        return result
    }

    internal companion object {
        const val INSIDE_SEPARATOR = ","
    }

}

internal fun Arg.extractValue(executionContext: PermissionExecutionContext): String =
    when (this) {
        is EnvironmentVar -> executionContext.environmentFieldValues[value]
            ?: throw IllegalArgumentException(
                "No info for environment arg $value in policy ${executionContext.policySet}.${executionContext.policy}"
            )

        is EntityVar -> executionContext.entityFieldValues[value]
            ?: throw IllegalArgumentException(
                "No info for entity arg $value in policy ${executionContext.policySet}.${executionContext.policy}"
            )

        is ConstVar -> value
    }

class EntityVar(value: String) : Arg(value, "ENTITY_FIELD")

class EnvironmentVar(value: String) : Arg(value, "ENVIRONMENT") {
    internal companion object
}

class ConstVar(value: String) : Arg(value, "CONST")
