package ru.smart.common.api.error

class FieldValidationMessage(type: ApiErrorType, message: String, val fieldName: String, developMessage: String = "") : BaseMessage(type, message, developMessage) {
    override fun toString(): String {
        return "FieldValidationMessage(fieldName='$fieldName') ${super.toString()}"
    }
}
