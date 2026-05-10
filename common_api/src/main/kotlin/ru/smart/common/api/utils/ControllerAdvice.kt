package ru.smart.common.api.utils

import org.apache.logging.log4j.Level
import org.apache.logging.log4j.LogManager
import org.springframework.beans.ConversionNotSupportedException
import org.springframework.beans.TypeMismatchException
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageConversionException
import org.springframework.security.access.AccessDeniedException
import org.springframework.validation.BindException
import org.springframework.validation.BindingResult
import org.springframework.validation.FieldError
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException
import org.springframework.web.multipart.support.MissingServletRequestPartException
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import ru.smart.common.SmartException
import ru.smart.common.SmartUnauthorizedException
import ru.smart.common.SmartValidationException
import ru.smart.common.SmartConnectionException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartForbiddenException
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartLockedException
import ru.smart.common.SmartInternalErrorException
import ru.smart.common.SmartSQLException
import ru.smart.common.TranslationService
import ru.smart.common.api.error.*
import java.lang.reflect.UndeclaredThrowableException
import javax.validation.ConstraintViolationException

@ControllerAdvice
// TODO UndeclaredThrowableException
class ControllerAdvice(
    @Value("\${mobile.service-name}")
    val serviceName: String,
    @Value("\${mobile.show-debug-messages}")
    private val showDebugMessages: Boolean,
    @Value("\${spring.servlet.multipart.max-file-size}")
    private val maxFileSize: String,
    private val translationService: TranslationService
) : ResponseEntityExceptionHandler() {

    private val LOG = LogManager.getLogger(ControllerAdvice::class.java)

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatus,
        request: WebRequest
    ): ResponseEntity<Any> {
        val apiError = ApiError(
            HttpStatus.UNPROCESSABLE_ENTITY.value(),
            translationService.translate("validation.custom.error"),
            ApiErrorType.VALIDATION.value(),
            getValidationMessages(ex.bindingResult)
        )
        LOG.info("Exception: with message ${getValidationMessages(ex.bindingResult)}", ex)
        return handleExceptionInternal(ex, apiError, headers, HttpStatus.UNPROCESSABLE_ENTITY, request)
    }

    override fun handleBindException(
        ex: BindException,
        headers: HttpHeaders,
        status: HttpStatus,
        request: WebRequest
    ): ResponseEntity<Any> {
        val apiError = ApiError(
            HttpStatus.UNPROCESSABLE_ENTITY.value(),
            translationService.translate("validation.custom.error"),
//            ex.message,
            ApiErrorType.VALIDATION.value(),
            getValidationMessages(ex)
        )
        LOG.info("Exception: with message ${ex.message}", ex)
        return handleExceptionInternal(ex, apiError, headers, HttpStatus.UNPROCESSABLE_ENTITY, request)
    }

    override fun handleTypeMismatch(
        ex: TypeMismatchException,
        headers: HttpHeaders,
        status: HttpStatus,
        request: WebRequest
    ): ResponseEntity<Any> {
        //TODO: add errors composer
        val apiError = ApiError(
            HttpStatus.UNPROCESSABLE_ENTITY.value(),
            ex.localizedMessage,
            ApiErrorType.VALIDATION.value(),
            emptyList()
        )
        LOG.info("Exception: with message ${ex.localizedMessage}", ex)
        return handleExceptionInternal(ex, apiError, headers, HttpStatus.UNPROCESSABLE_ENTITY, request)
    }

    override fun handleMissingServletRequestPart(
        ex: MissingServletRequestPartException,
        headers: HttpHeaders,
        status: HttpStatus,
        request: WebRequest
    ): ResponseEntity<Any> {
        val apiError = ApiError(
            HttpStatus.UNPROCESSABLE_ENTITY.value(),
            ex.localizedMessage,
            ApiErrorType.VALIDATION.value(),
            emptyList()
        )
        LOG.info("Exception: with message ${ex.localizedMessage}", ex)
        return ResponseEntity(apiError, HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY)
    }

    override fun handleMissingServletRequestParameter(
        ex: MissingServletRequestParameterException,
        headers: HttpHeaders,
        status: HttpStatus,
        request: WebRequest
    ): ResponseEntity<Any> {
        val apiError = ApiError(
            HttpStatus.UNPROCESSABLE_ENTITY.value(),
            ex.localizedMessage,
            ApiErrorType.VALIDATION.value(),
            emptyList()
        )
        LOG.info("Exception: with message ${ex.localizedMessage}", ex)
        return ResponseEntity(apiError, HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY)
    }

    override fun handleNoHandlerFoundException(
        ex: NoHandlerFoundException,
        headers: HttpHeaders,
        status: HttpStatus,
        request: WebRequest
    ): ResponseEntity<Any> {
        val apiError =
            ApiError(HttpStatus.NOT_FOUND.value(), ex.localizedMessage, ApiErrorType.VALIDATION.value(), emptyList())
        LOG.info("Exception: with message ${ex.localizedMessage}", ex)
        return ResponseEntity(apiError, HttpHeaders(), HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(
        SmartException::class,
        SmartUnauthorizedException::class,
        SmartValidationException::class,
        SmartConnectionException::class,
        SmartNotFoundException::class,
        SmartForbiddenException::class,
        SmartBadRequestException::class,
        SmartLockedException::class
    )
    fun handleRootSmartException(ex: SmartException): ResponseEntity<Any> {
        // when here is just to remember to ADD @ExceptionHandler for specific Smart exception
        val exceptionHandle = when(ex) {
            is SmartInternalErrorException,
            is SmartValidationException,
            is SmartConnectionException,
            is SmartNotFoundException,
            is SmartForbiddenException,
            is SmartUnauthorizedException,
            is SmartBadRequestException,
            is SmartLockedException -> fun(): ResponseEntity<Any> {
                val apiError = ex.toApiError(showDebugMessages, serviceName, translationService)
                LOG.log(ex.logLevel, "apiError: $apiError", ex)

                return ResponseEntity(apiError, HttpHeaders(), HttpStatus.valueOf(apiError.code))
            }
            is SmartSQLException -> TODO()
        }

        return exceptionHandle()
    }

    @ExceptionHandler(ApiValidationException::class)
    fun handleValidateException(ex: ApiValidationException): ResponseEntity<Any> {
        LOG.info("handleValidateException ValidationException: , message ${ex.message}", ex)
        return ResponseEntity(
            ApiError(HttpStatus.UNPROCESSABLE_ENTITY.value(), ex.message, ApiErrorType.VALIDATION.value(), emptyList()),
            HttpHeaders(),
            HttpStatus.UNPROCESSABLE_ENTITY
        )
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleMethodArgumentTypeMismatch(
        ex: MethodArgumentTypeMismatchException,
        request: WebRequest
    ): ResponseEntity<Any> {
        val apiError =
            ApiError(HttpStatus.BAD_REQUEST.value(), ex.localizedMessage, ApiErrorType.VALIDATION.value(), emptyList())
        LOG.info("Exception: with message ${ex.localizedMessage}", ex)
        return ResponseEntity(apiError, HttpHeaders(), HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(ex: ConstraintViolationException, request: WebRequest): ResponseEntity<Any> {
        var httpStatus = HttpStatus.BAD_REQUEST
        var message = ex.message
        val fieldValidationDetails: List<FieldValidationMessage> = ex.constraintViolations.map { violation ->
            val index = violation.propertyPath
                .toString()
                .substringAfter("[", "")
                .substringBefore("]", "")
                .toIntOrNull()

            if (index != null) {
                httpStatus = HttpStatus.UNPROCESSABLE_ENTITY
                message = translationService.translate("validation.custom.error")
                FieldValidationMessage(
                    type = ApiErrorType.VALIDATION,
                    fieldName = violation.propertyPath.last().name,
                    message = violation.message,
                    developMessage = index.toString()
                )
            } else {
                FieldValidationMessage(
                    type = ApiErrorType.VALIDATION,
                    fieldName = violation.propertyPath.last().name,
                    message = violation.message
                )
            }
        }

        val apiError =
            ApiError(
                httpStatus.value(),
                message,
                ApiErrorType.VALIDATION.value(),
                fieldValidationDetails)
        LOG.warn("Exception: with message ${ex.localizedMessage}", ex)
        return ResponseEntity(apiError, HttpHeaders(), httpStatus)
    }

    /* 4xx */

    override fun handleHttpRequestMethodNotSupported(
        ex: HttpRequestMethodNotSupportedException,
        headers: HttpHeaders,
        status: HttpStatus,
        request: WebRequest
    ): ResponseEntity<Any> {
        LOG.info(
            "handleHttpRequestMethodNotSupported HttpRequestMethodNotSupportedException: with status $status, message ${ex.localizedMessage}",
            ex
        )
        val builder = StringBuilder()
            .append(ex.method)
            .append(" method is not supported for this request. Supported methods are: ")
        ex.supportedHttpMethods?.forEach { t -> builder.append("$t ") }

        val apiError = ApiError(
            HttpStatus.METHOD_NOT_ALLOWED.value(),
            builder.toString(),
            ApiErrorType.VALIDATION.value(),
            emptyList()
        )
        return ResponseEntity(apiError, HttpHeaders(), HttpStatus.METHOD_NOT_ALLOWED)
    }

    override fun handleConversionNotSupported(
        ex: ConversionNotSupportedException,
        headers: HttpHeaders,
        status: HttpStatus,
        request: WebRequest
    ): ResponseEntity<Any> {
        LOG.warn("handleConversionNotSupported ConversionNotSupportedException: ${ex.message} $request", ex)
        val apiError =
            ApiError(HttpStatus.UNPROCESSABLE_ENTITY.value(), ex.message, ApiErrorType.VALIDATION.value(), emptyList())
        return ResponseEntity(apiError, HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY)
    }

    override fun handleHttpMediaTypeNotSupported(
        ex: HttpMediaTypeNotSupportedException,
        headers: HttpHeaders,
        status: HttpStatus,
        request: WebRequest
    ): ResponseEntity<Any> {
        LOG.info(
            "handleHttpMediaTypeNotSupported HttpMediaTypeNotSupportedException: with status $status, message ${ex.localizedMessage}",
            ex
        )
        val builder = StringBuilder()
            .append(ex.contentType)
            .append(" media type is not supported. Supported media types are ")
        ex.supportedMediaTypes.forEach { t -> builder.append("$t ") }

        val apiError = ApiError(
            HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(),
            builder.toString(),
            ApiErrorType.VALIDATION.value(),
            emptyList()
        )
        return ResponseEntity(apiError, HttpHeaders(), HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    }

    /* 5xx */
    @ExceptionHandler(Exception::class)
    fun handleAll(ex: Exception, request: WebRequest): ResponseEntity<Any> {

        LOG.warn("error ${ex.javaClass.name}", ex)

        when (ex) {
            is SmartException -> {
                return handleRootSmartException(ex)
            }

            is HttpMessageConversionException -> {
                val apiError = ApiError(
                    HttpStatus.UNPROCESSABLE_ENTITY.value(),
                    "Cannot find parameter",
                    ApiErrorType.VALIDATION.value(),
                    listOf(BaseMessage(ApiErrorType.VALIDATION, ex.cause?.message.toString()))
                )
                return ResponseEntity(apiError, HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY)
            }
            is AccessDeniedException -> {
                val apiError = ApiError(
                    HttpStatus.FORBIDDEN.value(),
                    translationService.translate("permission.denied"),
                    ApiErrorType.PERMISSION_DENIED.value(),
                    listOf(BaseMessage(ApiErrorType.VALIDATION, ex.cause?.message.toString()))
                )
                return ResponseEntity(apiError, HttpHeaders(), HttpStatus.FORBIDDEN)
            }
            is UndeclaredThrowableException -> {
                val cause = ex.cause

                if (cause is SmartException) {
                    return handleRootSmartException(cause)
                }
                if (ex.cause is ValidationFieldException) {
                    val apiError = ApiError(
                        HttpStatus.UNPROCESSABLE_ENTITY.value(),
                        (ex.cause as ValidationFieldException).message,
                        ApiErrorType.VALIDATION.value(),
                        (ex.cause as ValidationFieldException).details
                    )
                    return ResponseEntity(apiError, HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY)
                }
                val apiError = ApiError(
                    HttpStatus.UNPROCESSABLE_ENTITY.value(),
                    translationService.translate("validation.custom.error"),
                    ApiErrorType.VALIDATION.value(),
                    getValidationUndeclaredMessages(ex)
                )
                return ResponseEntity(apiError, HttpHeaders(), HttpStatus.FORBIDDEN)
            }
            is ValidationFieldException -> {
                val apiError = ApiError(
                    HttpStatus.UNPROCESSABLE_ENTITY.value(),
                    ex.message,
                    ApiErrorType.VALIDATION.value(),
                    ex.details
                )
                return ResponseEntity(apiError, HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY)
            }
            is MaxUploadSizeExceededException -> {
                val apiError = ApiError(
                    HttpStatus.PAYLOAD_TOO_LARGE.value(),
                    translationService.translate("validation.dashboard.file.invalid.size", maxFileSize),
                    HttpStatus.PAYLOAD_TOO_LARGE.name,
                    listOf()
                )
                return ResponseEntity(apiError, HttpHeaders(), HttpStatus.PAYLOAD_TOO_LARGE)
            }
        }

        LOG.error("handleAll Exception: class ${ex.javaClass.name}, message ${ex.localizedMessage}")
        val apiError = ApiError(
            HttpStatus.INTERNAL_SERVER_ERROR.value(), ex.localizedMessage, ApiErrorType.VALIDATION.value(), listOf(
                BaseMessage(
                    ApiErrorType.INTERNAL, ex.cause?.message.toString()
                )
            )
        )
        return ResponseEntity(apiError, HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR)
    }

    /**
     * Returns list of messages which contains detailed information about validation errors
     */
    private fun getValidationMessages(result: BindingResult): List<BaseMessage> {
        return result.allErrors.map {
            when (it) {
                is FieldError -> FieldValidationMessage(ApiErrorType.VALIDATION, it.defaultMessage ?: "", it.field)
                else -> BaseMessage(ApiErrorType.VALIDATION, it.defaultMessage ?: "")
            }
        }
    }

    private fun getValidationUndeclaredMessages(ex: UndeclaredThrowableException?): List<BaseMessage> {
        if (ex == null) return listOf()
        val message =
            if (ex.cause is ApiValidationException) (ex.cause as ApiValidationException).message else ex.localizedMessage
        return listOf(BaseMessage(ApiErrorType.VALIDATION, message))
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
}
