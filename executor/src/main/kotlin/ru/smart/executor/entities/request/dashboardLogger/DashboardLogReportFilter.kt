package ru.smart.executor.entities.request.dashboardLogger

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.PageRequestApiModel
import ru.smart.executor.validators.annotations.date.ValidDateFormat
import javax.validation.constraints.Pattern

@JsonIgnoreProperties(ignoreUnknown = true)
data class DashboardLogReportFilter(
    @Schema(
        description = ApiModelConstants.DashboardLog.DASHBOARD_UUID,
        required = false,
        example = ApiModelConstants.UUID_EXAMPLE
    )
    @field:Pattern(regexp = ApiModelConstants.UUID_REGEX, message = "{validation.invalid.format}")
    val dashboardUUID: String? = null,

    @Schema(
        description = ApiModelConstants.DashboardLog.CONTENT_UUID,
        required = false,
        example = ApiModelConstants.UUID_EXAMPLE
    )
    @field:Pattern(regexp = ApiModelConstants.UUID_REGEX, message = "{validation.invalid.format}")
    val contentUUID: String? = null,

    @Schema(
        description = ApiModelConstants.DashboardLog.LOG_ACTION_START_DATE,
        required = false,
        example = ApiModelConstants.DATE_ISO_EXAMPLE
    )
    @ValidDateFormat(fieldName =  "loggerActionStartDate")
    val logActionStartDate: String? = null,

    @Schema(
        description = ApiModelConstants.DashboardLog.LOG_ACTION_END_DATE,
        required = false,
        example = ApiModelConstants.DATE_ISO_EXAMPLE
    )
    @ValidDateFormat(fieldName = "loggerActionStartDate")
    val logActionEndDate: String? = null,

    @Schema(
        description = ApiModelConstants.Pageable.PAGE,
        example = ApiModelConstants.Pageable.PAGE_EXAMPLE
    )
    override val page: Int = 1,

    @Schema(
        description = ApiModelConstants.Pageable.PAGE_SIZE,
        example = ApiModelConstants.Pageable.PAGE_SIZE_EXAMPLE
    )
    override val pageSize: Int = 20,

    @Schema(description = ApiModelConstants.Pageable.SORT_BY)
    override val sortBy: String? = null,

    @Schema(
        description = ApiModelConstants.Pageable.SORT_ORDER,
        example = ApiModelConstants.Pageable.SORT_ORDER_EXAMPLE
    )
    override val sortOrder: String? = null,
) : PageRequestApiModel