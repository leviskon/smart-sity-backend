package ru.smart.common.api.error

class ValidationFieldException(override var message:String, var details: List<BaseMessage>): Exception(message)
