package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestParam
import ru.smart.executor.entities.request.group.CreateGroupApiRequest
import ru.smart.executor.entities.request.group.UpdateGroupApiRequest
import ru.smart.executor.entities.response.group.GroupApiModel
import ru.smart.executor.services.GroupService
import javax.validation.Valid

@RestController
@RequestMapping("/smart-city/api/v1/groups")
class GroupController(
    private val groupService: GroupService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @PostMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Create group", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun createGroup(
        @Valid @RequestBody request: CreateGroupApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : GroupApiModel {
        logger.info("Host ${header.host} has got POST 'Create group' request with request $request")
        val groupApiModel = groupService.createGroup(request)
        logger.info("Send response after create group. GroupApiModel: $groupApiModel")
        return groupApiModel
    }

    @PutMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Update group", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun updateGroup(
        @Valid @RequestBody request: UpdateGroupApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : GroupApiModel {
        logger.info("Host ${header.host} has got PUT 'Update group' request with request $request")
        val groupApiModel = groupService.updateGroup(request)
        logger.info("Send response after update group. GroupApiModel: $groupApiModel")
        return groupApiModel
    }

    @DeleteMapping("/{groupUUID}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Delete group by UUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun deleteGroup(
        @PathVariable groupUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got Delete 'Delete group' by groupUUID: $groupUUID")
        groupService.deleteGroup(groupUUID)
        logger.info("Send response after delete group. HTTP STATUS: 204 (NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get groups", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.READ')")
    fun getGroups(
        @RequestParam("searchByName", required = false) searchByGroupName: String? = null,
        @RequestHeader header: HttpHeaders,
    ) : List<GroupApiModel> {
        logger.info("Host ${header.host} has got GET 'Get content groups'")
        val groupApiModels = groupService.getGroups(searchByGroupName)
        logger.info("Send response after get content groups. HTTP STATUS: GroupApiModel list: $groupApiModels")
        return groupApiModels
    }

    @GetMapping("/{groupUUID}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get content group by UUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.READ')")
    fun getGroup(
        @PathVariable groupUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : GroupApiModel {
        logger.info("Host ${header.host} has got GET 'Get content group' by groupUUID: $groupUUID")
        val groupApiModel = groupService.getGroup(groupUUID)
        logger.info("Send response after get content group. GroupApiModel: $groupApiModel")
        return groupApiModel
    }
}