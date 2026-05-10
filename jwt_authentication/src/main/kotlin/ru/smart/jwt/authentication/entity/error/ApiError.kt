package ru.smart.jwt.authentication.entity.error

data class ApiError(
    val code: Int, val message: String?, val error: String, val detailedMessages: List<String>
) {
    override fun toString(): String {
        return "ApiError(code=$code, message=$message, error='$error', detailedMessages=$detailedMessages)"
    }
}
