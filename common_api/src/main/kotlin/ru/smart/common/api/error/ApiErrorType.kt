package ru.smart.common.api.error

import com.fasterxml.jackson.annotation.JsonValue

enum class ApiErrorType(private val message: String) {

    AUTH_REQUIRED("AuthRequired"),
    AUTH_FAILED("AuthenticationFailed"),
    INVALID_REFRESH_TOKEN("InvalidRefreshToken"),
    INVALID_ACCESS_TOKEN("InvalidAccessToken"),
    PERMISSION_DENIED("PermissionDenied"),
    UNKNOWN_ERROR("Unknown"),
    VALIDATION("Validation"),
    INTERNAL("Internal"),
    BAD_REQUEST("BadRequest"),
    NOT_FOUND("NotFound");


    @JsonValue
    fun value() : String {
        return this.message
    }
}
