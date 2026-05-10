package ru.smart.common.api.error

import ru.smart.common.CauseInfo

data class DebugInfo(
    val causeInfo: CauseInfo,
    val servicesPath: String
)
