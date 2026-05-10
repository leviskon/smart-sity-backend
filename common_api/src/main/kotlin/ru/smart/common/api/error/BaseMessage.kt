package ru.smart.common.api.error

open class BaseMessage {
    val type: ApiErrorType
    val message: String
    var developerMessage: String = ""

    constructor(type : ApiErrorType, message: String, developerMessage: String) {
        this.type = type
        this.message = message
        this.developerMessage = developerMessage
    }

    constructor(type : ApiErrorType, message: String) {
        this.type = type
        this.message = message
    }

    override fun toString(): String {
        return "BaseMessage(type=$type, message='$message', developerMessage='$developerMessage')"
    }
}

