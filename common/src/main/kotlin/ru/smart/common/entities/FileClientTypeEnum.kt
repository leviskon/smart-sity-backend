package ru.smart.common.entities

enum class FileClientTypeEnum {

    DASHBOARD,
    MEDIA,
    USER;

    fun isDashboard(): Boolean {
        return when (this) {
            DASHBOARD -> true
            else -> false
        }
    }

    fun isMedia(): Boolean {
        return when (this) {
            MEDIA -> true
            else -> false
        }
    }

    fun isUser(): Boolean {
        return when (this) {
            USER -> true
            else -> false
        }
    }

}