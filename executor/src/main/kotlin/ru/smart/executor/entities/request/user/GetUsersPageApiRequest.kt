package ru.smart.executor.entities.request.user

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.identity.UserGroupEnum
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.PageRequestApiModel
import java.util.*

@JsonIgnoreProperties(ignoreUnknown = true)
data class GetUsersPageApiRequest(

    @Schema(description = "Search by email", required = false)
    val search: String? = null,

    @Schema(description = "Client UUID filter", required = false, example = ApiModelConstants.UUID_EXAMPLE)
    var clientUUID: UUID? = null,

    @Schema(description = "User group role filter", required = false)
    val groupName: UserGroupEnum? = null,

    @Schema(description = "Page", required = false, example = "1")
    override val page: Int = 1,

    @Schema(description = "Page size", required = false, example = "20")
    override val pageSize: Int = 20,

    @Schema(description = "Sort by", required = false)
    override val sortBy: String? = "created",

    @Schema(description = "Sort order", required = false, example = "desc")
    override val sortOrder: String? = "desc"
) : PageRequestApiModel