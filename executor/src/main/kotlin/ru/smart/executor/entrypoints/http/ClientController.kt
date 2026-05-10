package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import ru.smart.executor.entities.request.client.CreateClientApiRequest
import ru.smart.executor.entities.request.client.UpdateClientApiRequest
import ru.smart.executor.entities.response.client.ClientApiModel
import ru.smart.executor.services.ClientService
import javax.validation.Valid

@RestController
@RequestMapping("/smart-city/api/v1/clients")
class ClientController(
    private val clientService: ClientService
) {

    private val logger = LogManager.getLogger(this::class.java)

    @PostMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Create client",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun createClient(
        @Valid @RequestBody request: CreateClientApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ClientApiModel {
        logger.info("Host ${header.host} has got POST 'Create client' with request $request")
        val contentClientApiModel = clientService.createContentClient(request)
        logger.info("Send response after create client. ContentClientApiModel: $contentClientApiModel")
        return contentClientApiModel
    }

    @PutMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Update client",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun updateClient(
        @Valid @RequestBody request: UpdateClientApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ClientApiModel {
        logger.info("Host ${header.host} has got PUT 'Update client' with request $request")
        val contentClientApiModel = clientService.updateClient(request)
        logger.info("Send response after update client. ContentClientApiModel: $contentClientApiModel")
        return contentClientApiModel
    }

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get clients",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getClients(
        @RequestParam("searchByName", required = false) searchByContentClientName: String? = null,
        @RequestHeader header: HttpHeaders,
    ) : List<ClientApiModel> {
        logger.info("Host ${header.host} has got GET 'Get client list' by RequestParam $searchByContentClientName")
        val clientApiModels = clientService.getClients(searchByContentClientName)
        logger.info("Send response after get client list. ClientApiModel list: $clientApiModels")
        return clientApiModels
    }

    @GetMapping("/{clientUUID}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get client",
        security = [io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getClient(
        @PathVariable clientUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ClientApiModel {
        logger.info("Host ${header.host} has got GET 'Get client' by clientUUID: $clientUUID")
        val contentClientApiModel = clientService.getClient(clientUUID)
        logger.info("Send response after get client. ClientApiModel: $contentClientApiModel")
        return contentClientApiModel
    }

    @DeleteMapping("/{clientUUID}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Delete client",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun deleteClient(
        @PathVariable clientUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got DELETE 'Delete client' by clientUUID: $clientUUID")
        clientService.deleteClient(clientUUID)
        logger.info("Send response after delete client. HTTP STATUS: 204 (NO CONTENT)")
        return ResponseEntity.noContent().build()
    }
}