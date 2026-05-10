package ru.smart.executor.entities.request.user

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.logger.LogEventTypeEnum
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.PageRequestApiModel
import ru.smart.executor.validators.annotations.date.ValidDateFormat

data class GetUserLogsPageRequest(
    @Schema(description = "Search by payload", required = false)
    val search: String? = null,

    @Schema(description = "Filter by log event type", required = false)
    val logEventType: LogEventTypeEnum? = null,

    @Schema(description = "Start date for log filtering", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @field:ValidDateFormat(fieldName = "startDate")
    val startDate: String? = null,

    @Schema(description = "End date for log filtering", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @field:ValidDateFormat(fieldName = "endDate")
    val endDate: String? = null,

    @Schema(description = "Page", required = false, example = "1")
    override val page: Int = 1,

    @Schema(description = "Page size", required = false, example = "20")
    override val pageSize: Int = 20,

    @Schema(description = "Sort by", required = false)
    override val sortBy: String? = null,

    @Schema(description = "Sort order", required = false, example = "desc")
    override val sortOrder: String? = null
) : PageRequestApiModel