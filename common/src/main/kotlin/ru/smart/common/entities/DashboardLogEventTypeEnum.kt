package ru.smart.common.entities

enum class DashboardLogEventTypeEnum {

    LOGIN,          // регистрация устройства
    VIDEO_START,    // запуск видео
    ERROR;          // ошибка

    companion object {
        fun toTypeOrNull(value: String): DashboardLogEventTypeEnum? {
            return runCatching { DashboardLogEventTypeEnum.valueOf(value) }.getOrNull()
        }
    }
}