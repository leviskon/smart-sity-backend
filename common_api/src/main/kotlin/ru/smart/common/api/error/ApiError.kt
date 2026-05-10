package ru.smart.common.api.error

data class ApiError(
    val code: Int, val message: String?, val error: String, val detailedMessages: List<BaseMessage>,
    val debugInfo: DebugInfo? = null
) {
    override fun toString(): String {
        return "ApiError(code=$code, message=$message, error='$error', detailedMessages=$detailedMessages)"
    }
}
