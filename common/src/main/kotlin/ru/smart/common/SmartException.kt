package ru.smart.common

import java.lang.RuntimeException

sealed class SmartException : RuntimeException {
    private val servicesListInner = mutableListOf<String>()

    val servicesList: List<String>
        get() = servicesListInner

    fun markInsideService(serviceName: String) {
        val last = servicesListInner.lastOrNull()

        if (last != serviceName) {
            servicesListInner.add(serviceName)
        }
    }

    constructor(message: String) : super(message)

    constructor(message: String, cause: Throwable) : super(message, cause)
}

interface SmartExceptionWithCause {
    val causeInfo: CauseInfo
}

class SmartSQLException(
        message: String,
        override val causeInfo: CauseInfo
) : SmartException(message), SmartExceptionWithCause

class SmartInternalErrorException(
        message: String,
        override val causeInfo: CauseInfo
) : SmartException(message), SmartExceptionWithCause

class SmartConnectionException(
        message: String,
        override val causeInfo: CauseInfo
) : SmartException(message), SmartExceptionWithCause

class SmartValidationException(
    message: String,
    val fieldValidationDetails: List<ExceptionFieldValidationDetail> = emptyList(),
    val type: ValidationType = ValidationType.COMMON
) : SmartException(message) {

    enum class ValidationType {
        COMMON,
        CUSTOMER_ID_NOT_UNIQUE
    }
}

class SmartNotFoundException(
        message: String
) : SmartException(message)

class SmartForbiddenException(
        message: String
) : SmartException(message)

class SmartUnauthorizedException(
        message: String
) : SmartException(message)

class SmartBadRequestException(
        message: String
) : SmartException(message)

class SmartLockedException(
        message: String
) : SmartException(message)
