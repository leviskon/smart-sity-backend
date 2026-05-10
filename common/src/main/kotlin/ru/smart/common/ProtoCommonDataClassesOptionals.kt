@file:Suppress("WHEN_ENUM_CAN_BE_NULL_IN_JAVA", "unused")
package ru.smart.common

import org.joda.time.DateTime
import org.joda.time.LocalDate
import org.joda.time.LocalDateTime
import org.joda.time.LocalTime
import ru.smart.common.grpc.gen.*
import java.sql.Timestamp


val DateTimeMsg.value: DateTime
    get() = DateTimeFormats.zonedDateTimeFormat.parseDateTime(this.serializedDateTime)

fun DateTime.toMsg(): DateTimeMsg =
    DateTimeMsg.newBuilder()
        .setSerializedDateTime(this.toString(DateTimeFormats.zonedDateTimeFormat))
        .build()

fun DateTime.toOptionalMsg(): OptionalDateTimeMsg =
    (this as DateTime?).toMsg()

val TimestampMsg.value: Timestamp
    get() = Timestamp(this.serializedTimestamp)

fun Timestamp.toMsg(): TimestampMsg =
    TimestampMsg.newBuilder()
        .setSerializedTimestamp(this.time)
        .build()

fun Timestamp.toOptionalMsg(): OptionalTimestampMsg =
    (this as Timestamp?).toMsg()

val LocalDateTimeMsg.value: LocalDateTime
    get() = DateTimeFormats.localDateTimeFormat.parseLocalDateTime(this.serializedLocalDateTime)

fun LocalDateTime.toMsg(): LocalDateTimeMsg =
    LocalDateTimeMsg.newBuilder()
        .setSerializedLocalDateTime(this.toString(DateTimeFormats.localDateTimeFormat))
        .build()

fun LocalDateTime.toOptionalMsg(): OptionalLocalDateTimeMsg =
    (this as LocalDateTime?).toMsg()

val LocalTimeMsg.value: LocalTime
    get() = DateTimeFormats.scheduleLocalTimeFormat.parseLocalTime(this.serializedLocalTime)

fun LocalTime.toMsg(): LocalTimeMsg =
    LocalTimeMsg.newBuilder()
        .setSerializedLocalTime(this.toString(DateTimeFormats.scheduleLocalTimeFormat))
        .build()

fun LocalTime.toOptionalMsg(): OptionalLocalTimeMsg =
    (this as LocalTime?).toMsg()

fun LocalDate.toMsg(): LocalDateMsg =
    LocalDateMsg.newBuilder()
        .setSerializedLocalDate(this.toString(DateTimeFormats.localDateFormat))
        .build()

fun LocalDate.toOptionalMsg(): OptionalLocalDateMsg =
    (this as LocalDate?).toMsg()

val LocalDateMsg.value: LocalDate
    get() = DateTimeFormats.localDateFormat.parseLocalDate(this.serializedLocalDate)

// DateTime
val OptionalDateTimeMsg.value: DateTime?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit optional")
            InitState.SET -> this.sourceDateTime.value
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

val OptionalDateTimeMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

fun DateTime?.toMsg(): OptionalDateTimeMsg {
    return if (this == null) {
        OptionalDateTimeMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalDateTimeMsg.newBuilder()
            .setSourceDateTime(this.toMsg())
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.DateTime: OptionalDateTimeMsg
    get() = OptionalDateTimeMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()
//

// Timestamp
val OptionalTimestampMsg.value: Timestamp?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit optional")
            InitState.SET -> this.sourceTimestamp.value
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

val OptionalTimestampMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

fun Timestamp?.toMsg(): OptionalTimestampMsg {
    return if (this == null) {
        OptionalTimestampMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalTimestampMsg.newBuilder()
            .setSourceTimestamp(this.toMsg())
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.Timestamp: OptionalTimestampMsg
    get() = OptionalTimestampMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()
//

// LocalDateTime
val OptionalLocalDateTimeMsg.value: LocalDateTime?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit optional")
            InitState.SET -> this.sourceLocalDateTime.value
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

val OptionalLocalDateTimeMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

fun LocalDateTime?.toMsg(): OptionalLocalDateTimeMsg {
    return if (this == null) {
        OptionalLocalDateTimeMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalLocalDateTimeMsg.newBuilder()
            .setSourceLocalDateTime(this.toMsg())
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.LocalDateTime: OptionalLocalDateTimeMsg
    get() = OptionalLocalDateTimeMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()

// LocalTime
val OptionalLocalTimeMsg.value: LocalTime?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit optional")
            InitState.SET -> this.sourceLocalTime.value
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

val OptionalLocalTimeMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

fun LocalTime?.toMsg(): OptionalLocalTimeMsg {
    return if (this == null) {
        OptionalLocalTimeMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalLocalTimeMsg.newBuilder()
            .setSourceLocalTime(this.toMsg())
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.LocalTime: OptionalLocalTimeMsg
    get() = OptionalLocalTimeMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()
//

// LocalDate
val OptionalLocalDateMsg.value: LocalDate?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit optional")
            InitState.SET -> this.sourceLocalDate.value
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

val OptionalLocalDateMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

fun LocalDate?.toMsg(): OptionalLocalDateMsg {
    return if (this == null) {
        OptionalLocalDateMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalLocalDateMsg.newBuilder()
            .setSourceLocalDate(this.toMsg())
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.LocalDate: OptionalLocalDateMsg
    get() = OptionalLocalDateMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()


