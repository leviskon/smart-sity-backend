package ru.smart.common

import ru.smart.common.errors.ErrorCode
import ru.smart.common.errors.Errors
import java.util.UUID
import kotlin.getOrThrow

object UUIDUtil {

    val uuidStr: String
        get() = UUID.randomUUID().toString()

    val uuid: UUID
        get() = UUID.randomUUID()

    fun String.toUUID() : UUID {
        return runCatching { UUID.fromString(this) }
            .getOrElse {
                Errors.get<UUID>(
                    ErrorCode.BAD_REQUEST,
                    "error.uuid.invalid.format"
                ).getOrThrow()
            }
    }

    fun String.toUUIDOrNull(): UUID? {
        return runCatching { UUID.fromString(this) }.getOrNull()
    }
}
