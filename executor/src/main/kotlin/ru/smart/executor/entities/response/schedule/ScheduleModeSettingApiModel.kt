package ru.smart.executor.entities.response.schedule

data class ScheduleModeSettingApiModel(
    val startDateTime: String,
    val endDateTime: String,
    val opacity: Int,
)