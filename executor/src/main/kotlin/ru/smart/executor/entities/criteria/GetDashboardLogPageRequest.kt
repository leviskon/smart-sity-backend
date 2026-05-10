package ru.smart.executor.entities.criteria

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.web.bind.annotation.RequestParam
import ru.smart.common.entities.DashboardLogEventTypeEnum
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.PageRequestApiModel
import ru.smart.executor.validators.annotations.date.ValidDateFormat

data class GetDashboardLogPageRequest(

    @Schema(description = "Start date created", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @RequestParam
    @ValidDateFormat(fieldName = "startDate")
    val startDate: String? = null,

    @Schema(description = "End date created", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @RequestParam
    @ValidDateFormat(fieldName = "endDate")
    val endDate: String? = null,

    @JsonProperty(value = "timeZone")
    @Schema(description = "Временная зона", required = true)
    val timeZone: String,

    @Schema(description = "Event type for log filtering", required = false)
    @RequestParam
    val logType: DashboardLogEventTypeEnum? = null,

    @Schema(description = "Payload keyword for log filtering", required = false)
    @RequestParam
    val search: String? = null,

    @Schema(description = "Page", required = false, example = "1")
    @RequestParam
    override val page: Int = 1,

    @Schema(description = "Page size", required = false, example = "20")
    @RequestParam
    override val pageSize: Int = 20,

    @Schema(description = "Sort by", required = false)
    @RequestParam
    override val sortBy: String = "logCreated",

    @Schema(description = "Sort order", required = false, example = "desc")
    @RequestParam
    override val sortOrder: String = "desc"

)  : PageRequestApiModel