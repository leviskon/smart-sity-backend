package ru.smart.common.api.error

import io.netty.handler.codec.http.HttpResponseStatus
import org.springframework.http.HttpStatus
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartConnectionException
import ru.smart.common.SmartException
import ru.smart.common.SmartExceptionWithCause
import ru.smart.common.SmartForbiddenException
import ru.smart.common.SmartInternalErrorException
import ru.smart.common.SmartLockedException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartSQLException
import ru.smart.common.SmartUnauthorizedException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService

fun SmartException.toApiError(
    debug: Boolean = false,
    serviceName: String = "unknown-service",
    translationService: TranslationService
): ApiError {
    this.markInsideService(serviceName)
    val apiErrorType = this.apiErrorType
    val apiMessage = message
    val httpCode = when(this) {
        is SmartLockedException -> HttpStatus.UNPROCESSABLE_ENTITY.value()
        else -> this.httpCode
    }

    return ApiError(
        httpCode,
        apiMessage,
        this::class.simpleName.toString(),
        if (this is SmartValidationException) {
            this.fieldValidationDetails.map {
                FieldValidationMessage(
                    apiErrorType,
                    it.message,
                    it.fieldName
                )
            }
        } else {
            emptyList()
        },
        if (debug && this is SmartExceptionWithCause) {
            DebugInfo(
                // TODO ApiError converter should be in api utils and also it should add api service name to the services list
                servicesPath = servicesList.reversed().joinToString(separator = " <- "),
                causeInfo = this.causeInfo
            )
        } else {
            null
        }
    )
}

val SmartException.apiErrorType: ApiErrorType
    get() = when (this) {
        is SmartInternalErrorException -> ApiErrorType.INTERNAL
        is SmartValidationException -> ApiErrorType.VALIDATION
        is SmartConnectionException -> ApiErrorType.INTERNAL
        is SmartNotFoundException -> ApiErrorType.NOT_FOUND
        is SmartForbiddenException -> ApiErrorType.AUTH_FAILED
        is SmartUnauthorizedException -> ApiErrorType.AUTH_REQUIRED
        is SmartBadRequestException -> ApiErrorType.BAD_REQUEST
        is SmartLockedException -> ApiErrorType.VALIDATION
        else -> ApiErrorType.UNKNOWN_ERROR
    }

val SmartException.httpCode: Int
    get() = when (this) {
        is SmartInternalErrorException -> HttpResponseStatus.INTERNAL_SERVER_ERROR.code()
        is SmartValidationException -> HttpResponseStatus.UNPROCESSABLE_ENTITY.code()
        is SmartConnectionException -> HttpResponseStatus.SERVICE_UNAVAILABLE.code()
        is SmartNotFoundException -> HttpResponseStatus.NOT_FOUND.code()
        is SmartForbiddenException -> HttpResponseStatus.FORBIDDEN.code()
        is SmartUnauthorizedException -> HttpResponseStatus.UNAUTHORIZED.code()
        is SmartBadRequestException -> HttpResponseStatus.BAD_REQUEST.code()
        is SmartLockedException -> HttpResponseStatus.UNPROCESSABLE_ENTITY.code()
        is SmartSQLException -> HttpResponseStatus.UNPROCESSABLE_ENTITY.code()
    }
