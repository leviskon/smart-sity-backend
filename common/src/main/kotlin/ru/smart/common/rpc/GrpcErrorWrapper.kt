package ru.smart.common.rpc

import com.google.protobuf.Any
import com.google.rpc.Code
import com.google.rpc.Status
import io.grpc.StatusException
import io.grpc.StatusRuntimeException
import io.grpc.protobuf.StatusProto
import io.grpc.stub.StreamObserver
import io.netty.handler.codec.http.HttpResponseStatus
import org.apache.logging.log4j.Level
import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import ru.smart.common.*
import ru.smart.common.grpc.gen.CauseInfoMsg
import ru.smart.common.grpc.gen.SmartExceptionMsg
import ru.smart.common.grpc.gen.SmartExceptionType
import java.lang.reflect.UndeclaredThrowableException

@Service
class GrpcErrorWrapper(
    @Value("\${mobile.service-name}")
    val serviceName: String
) {
    private val LOG = LogManager.getLogger(this::class.java)

    fun <T> entrypoint(responseObserver: StreamObserver<T>, action: () -> T) {
        try {
            val response = action()
            responseObserver.onNext(response)
            responseObserver.onCompleted()
        } catch (t: Throwable) {
            val handlableThrowable = when (t) {
                // This is for Aspect handling, because aspect modifies which exception could be thrown
                // An workaround is to make SmartException extend RuntimeException (to make it unchecked)
                // but it obviously is not a good solution
                // Also it could be resolved by adding @Throws annotation to any GrpcClient method
                is UndeclaredThrowableException -> t.cause!!
                is StatusRuntimeException -> t.toSmartException()
                else -> t
            }
            if (handlableThrowable is SmartException) {
                handlableThrowable.markInsideService(serviceName)
            }
            LOG.log(logLevelForThrowable(handlableThrowable), messageForThrowable(handlableThrowable), t)
            responseObserver.onError(buildForThrowable(handlableThrowable))
        }
    }

    fun <T> entrypoint(action: () -> Mono<T>): Mono<T> {
        return action().onErrorMap { e ->
            val handlableThrowable = when (e) {
                // This is for Aspect handling, because aspect modifies which exception could be thrown
                // An workaround is to make SmartException extend RuntimeException (to make it unchecked)
                // but it obviously is not a good solution
                // Also it could be resolved by adding @Throws annotation to any GrpcClient method
                is UndeclaredThrowableException -> e.cause!!
                is StatusRuntimeException -> e.toSmartException()
                else -> e
            }
            if (handlableThrowable is SmartException) {
                handlableThrowable.markInsideService(serviceName)
            }
            LOG.log(logLevelForThrowable(handlableThrowable), messageForThrowable(handlableThrowable), e)
            buildForThrowable(handlableThrowable)
        }
    }

    private fun logLevelForThrowable(t: Throwable): Level {
        return when (t) {
            is SmartException -> t.logLevel
            else -> Level.ERROR
        }
    }

    private fun messageForThrowable(t: Throwable): String {
        return t.message.toString()
    }

    private fun buildForThrowable(t: Throwable): StatusException {
        val statusFrom = StatusProto.fromThrowable(t)
                ?: Status.newBuilder()
                        .setCode(Code.FAILED_PRECONDITION.number)
                        .setMessage(t.message.toString())
                        .build()

        val status = Status.newBuilder().apply {
            code = statusFrom.code
            message = statusFrom.message
            addDetails(
                    Any.pack(
                            throwableToSmartExceptionMsg(t)
                    )
            )
        }.build()

        return StatusProto.toStatusException(status)
    }

    private fun throwableToSmartExceptionMsg(t: Throwable): SmartExceptionMsg {
        val builder = SmartExceptionMsg.newBuilder()
        builder.setMessage(t.message.toString())
        if (t is SmartException) {
            builder.addAllServicePathNames(t.servicesList)
        } else {
            builder.addServicePathNames(serviceName)
        }
        builder.type = when (t) {
            is SmartException -> when (t) {
                is SmartInternalErrorException -> SmartExceptionType.INTERNAL_ERROR
                is SmartValidationException -> SmartExceptionType.VALIDATION
                is SmartConnectionException -> SmartExceptionType.CONNECTION
                is SmartNotFoundException -> SmartExceptionType.NOT_FOUND
                is SmartForbiddenException -> SmartExceptionType.FORBIDDEN
                is SmartUnauthorizedException -> SmartExceptionType.UNAUTHORIZED
                is SmartBadRequestException -> SmartExceptionType.BAD_REQUEST
                is SmartLockedException -> SmartExceptionType.LOCKED
                is SmartSQLException -> SmartExceptionType.SQL
            }
            else -> SmartExceptionType.INTERNAL_ERROR
        }
        if (t is SmartValidationException) {
            builder.setValidationExceptionType(t.type.name)
            builder.addAllValidationMessages(t.fieldValidationDetails.map { it.toMsg() })
        }
        val setCauseAction = when (t) {
            is SmartException -> when (t) {
                is SmartExceptionWithCause -> fun() {
                    builder.setCause(t.causeInfo.toMsg())
                }
                else -> fun() { /* nothing to set */ }
            }
            else -> fun() { builder.setCause(causeToCauseInfo(t)) }
        }
        setCauseAction()

        return builder.build()
    }

    private fun causeToCauseInfo(cause: Throwable): CauseInfoMsg {
        return CauseInfoMsg.newBuilder().apply {
            setExceptionClassName(cause::class.simpleName)
            setMessage(cause.message.toString())
            addAllStackTrace(cause.stackTrace.map { it.toString() })
            if (cause.cause != null) {
                setOuterCause(causeToCauseInfo(cause.cause!!))
            }
        }.build()
    }
}

fun Throwable.toCauseInfo(): CauseInfo = CauseInfo(
        this::class.simpleName.toString(),
        this.message.toString(),
        this.stackTrace.map { it.toString() },
        this.cause?.toCauseInfo()
)

fun StatusRuntimeException.toSmartException(): SmartException {
    val SmartExceptionMsg =
            StatusProto.fromThrowable(this)?.detailsList?.firstOrNull()?.unpack(SmartExceptionMsg::class.java) ?:
            return SmartConnectionException(this.message.toString(), this.toCauseInfo())
    return SmartExceptionMsg.value
}

val SmartExceptionMsg.value: SmartException
    get() {
        val ex = when (type) {
            null,
            SmartExceptionType.UNRECOGNIZED -> error("Unknown exception")
            SmartExceptionType.VALIDATION -> SmartValidationException(
                    message,
                    validationMessagesList.map { it.value },
                SmartValidationException.ValidationType.valueOf(validationExceptionType)
            )
            SmartExceptionType.INTERNAL_ERROR -> SmartInternalErrorException(
                    message,
                    cause.value
            )
            SmartExceptionType.CONNECTION -> SmartConnectionException(
                    message,
                    cause.value
            )
            SmartExceptionType.SQL -> SmartSQLException(
                    message,
                    cause.value
            )
            SmartExceptionType.NOT_FOUND -> SmartNotFoundException(message)
            SmartExceptionType.FORBIDDEN -> SmartForbiddenException(message)
            SmartExceptionType.UNAUTHORIZED -> SmartUnauthorizedException(message)
            SmartExceptionType.BAD_REQUEST -> SmartBadRequestException(message)
            SmartExceptionType.LOCKED -> SmartLockedException(message)
        }

        servicePathNamesList.forEach {
            ex.markInsideService(it)
        }

        return ex
    }

val SmartException.logLevel: Level
    get() = when (this) {
        is SmartValidationException,
        is SmartBadRequestException,
        is SmartUnauthorizedException,
        is SmartForbiddenException,
        is SmartLockedException,
        is SmartNotFoundException -> Level.WARN
        is SmartConnectionException,
        is SmartSQLException,
        is SmartInternalErrorException -> Level.ERROR
    }

val SmartExceptionType?.httpCode: Int
    get() = when (this) {
        null,
        SmartExceptionType.UNRECOGNIZED -> error("Unknown exception")
        SmartExceptionType.VALIDATION -> HttpResponseStatus.UNPROCESSABLE_ENTITY.code()
        SmartExceptionType.INTERNAL_ERROR -> HttpResponseStatus.INTERNAL_SERVER_ERROR.code()
        SmartExceptionType.CONNECTION -> HttpResponseStatus.SERVICE_UNAVAILABLE.code()
        SmartExceptionType.NOT_FOUND -> HttpResponseStatus.NOT_FOUND.code()
        SmartExceptionType.FORBIDDEN -> HttpResponseStatus.FORBIDDEN.code()
        SmartExceptionType.UNAUTHORIZED -> HttpResponseStatus.UNAUTHORIZED.code()
        SmartExceptionType.BAD_REQUEST -> HttpResponseStatus.BAD_REQUEST.code()
        SmartExceptionType.LOCKED -> HttpResponseStatus.UNPROCESSABLE_ENTITY.code()
        SmartExceptionType.SQL -> HttpResponseStatus.UNPROCESSABLE_ENTITY.code()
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