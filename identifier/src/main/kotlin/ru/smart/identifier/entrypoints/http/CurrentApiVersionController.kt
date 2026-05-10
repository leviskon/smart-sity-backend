package ru.smart.identifier.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.HttpHeaders
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.smart.identifier.entities.response.current.api.version.CurrentApiVersionApiModel
import org.apache.logging.log4j.LogManager
import org.springframework.http.MediaType

@RestController
@RequestMapping("/identifier/api/current-api-version")
class CurrentApiVersionController {
    private val LOG = LogManager.getLogger(this::class.java)

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get current api version")
    fun get(
        @RequestHeader header: HttpHeaders
    ): CurrentApiVersionApiModel {
        LOG.info("Host ${header.host} has got GET 'Get current api version'")
        val currentApiVersionApiModel = CurrentApiVersionApiModel()
        LOG.info("Current version: $currentApiVersionApiModel")
        return currentApiVersionApiModel
    }
}
