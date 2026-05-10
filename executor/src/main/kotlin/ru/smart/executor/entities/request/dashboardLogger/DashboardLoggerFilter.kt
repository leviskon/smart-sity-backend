package ru.smart.executor.entities.request.dashboardLogger

import ru.smart.executor.entities.request.PageRequestApiModel

// TODO: Описание
data class DashboardLoggerFilter(
    val contentUUID: String? = null,
    val loggerType: String? = null,
    val loggerActionStartDate: String? = null,
    val loggerActionEndDate: String? = null,
    override val page: Int = 1,
    override val pageSize: Int = 20,
    override val sortBy: String? = null,
    override val sortOrder: String? = null,
) : PageRequestApiModel