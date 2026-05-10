package ru.smart.common.entities

enum class FileProcessMessageEnum(val messageKey: String) {
    PROCESSING("file.upload.processing"),
    COMPLETED("file.upload.completed"),
    ERROR("file.upload.error"),
    NOT_FOUND("file.upload.not.found")
}