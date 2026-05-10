package ru.smart.common

import ru.smart.common.grpc.gen.*
import java.math.BigDecimal

/**
 * Обработка основных типов передаваемых через grpc
 */
//***************** String *****************
val OptionalStringMsg.value: String?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit optional")
            InitState.SET -> this.sourceString
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

val OptionalStringMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

fun String?.toMsg(): OptionalStringMsg {
    return if (this == null) {
        OptionalStringMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalStringMsg.newBuilder()
            .setSourceString(this)
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.String: OptionalStringMsg
    get() = OptionalStringMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()

//***************** Int *****************
val OptionalIntMsg.value: Int?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit optional")
            InitState.SET -> this.sourceInt
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

val OptionalIntMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

fun Int?.toMsg(): OptionalIntMsg {
    return if (this == null) {
        OptionalIntMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalIntMsg.newBuilder()
            .setSourceInt(this)
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.Int: OptionalIntMsg
    get() = OptionalIntMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()

//***************** Long *****************
val OptionalLongMsg.value: Long?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit optional")
            InitState.SET -> this.sourceLong
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

val OptionalLongMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

fun Long?.toMsg(): OptionalLongMsg {
    return if (this == null) {
        OptionalLongMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalLongMsg.newBuilder()
            .setSourceLong(this)
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.Long: OptionalLongMsg
    get() = OptionalLongMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()

//***************** Boolean *****************
val OptionalBooleanMsg.value: Boolean?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit optional")
            InitState.SET -> this.sourceBoolean
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

val OptionalBooleanMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

fun Boolean?.toMsg(): OptionalBooleanMsg {
    return if (this == null) {
        OptionalBooleanMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalBooleanMsg.newBuilder()
            .setSourceBoolean(this)
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.Boolean: OptionalBooleanMsg
    get() = OptionalBooleanMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()

//***************** float *****************
val OptionalFloatMsg.value: Float?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit float optional")
            InitState.SET -> this.sourceFloat
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized float optional")
        }
    }

val OptionalFloatMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized float optional")
        }
    }

fun Float?.toMsg(): OptionalFloatMsg {
    return if (this == null) {
        OptionalFloatMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalFloatMsg.newBuilder()
            .setSourceFloat(this)
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.Float: OptionalFloatMsg
    get() = OptionalFloatMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()

//***************** double *****************
val OptionalDoubleMsg.value: Double?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit double optional")
            InitState.SET -> this.sourceDouble
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized double optional")
        }
    }

val OptionalDoubleMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized double optional")
        }
    }

fun Double?.toMsg(): OptionalDoubleMsg {
    return if (this == null) {
        OptionalDoubleMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalDoubleMsg.newBuilder()
            .setSourceDouble(this)
            .setStatus(InitState.SET)
            .build()
    }
}


val NullOptionalMsg.Double: OptionalDoubleMsg
    get() = OptionalDoubleMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()

object NullOptionalMsg

//***************** BigDecimal *****************
val OptionalBigDecimalMsg.value: BigDecimal?
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> throw IllegalStateException("Uninit optional")
            InitState.SET -> this.sourceBigDecimal.value
            InitState.NULL -> null
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

val OptionalBigDecimalMsg.initialized: Boolean
    get() {
        return when (this.status) {
            InitState.UNKNOWN -> false
            InitState.SET -> true
            InitState.NULL -> true
            InitState.UNRECOGNIZED -> throw IllegalStateException("Unrecognized optional")
        }
    }

fun BigDecimal?.toMsg(): OptionalBigDecimalMsg {
    return if (this == null) {
        OptionalBigDecimalMsg.newBuilder()
            .setStatus(InitState.NULL)
            .build()
    } else {
        OptionalBigDecimalMsg.newBuilder()
            .setSourceBigDecimal(this.toMsg())
            .setStatus(InitState.SET)
            .build()
    }
}

val NullOptionalMsg.BigDecimal: OptionalBigDecimalMsg
    get() = OptionalBigDecimalMsg.newBuilder()
        .setStatus(InitState.NULL)
        .build()

val BigDecimalMsg.value: BigDecimal
    get() = this.serializedBigDecimal.toBigDecimal()

fun BigDecimal.toMsg(): BigDecimalMsg =
    BigDecimalMsg.newBuilder()
        .setSerializedBigDecimal(this.toString())
        .build()

fun BigDecimal.toOptionalMsg(): OptionalBigDecimalMsg =
    (this as BigDecimal?).toMsg()