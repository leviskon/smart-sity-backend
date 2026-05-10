package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.smart.executor.entities.response.MainPageApiModel
import ru.smart.executor.services.MainPageService

@RestController
@Validated
@RequestMapping("/smart-city/api/v1/main-page")
class MainPageController(
    private val mainPageService: MainPageService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get dashboard content page", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getMainPage(
        @RequestHeader header: HttpHeaders
    ) : MainPageApiModel {
        logger.info("Host ${header.host} has got GET 'Get main page'.")
        val mainPage = mainPageService.getMainPage()
        logger.info("Send response after get main page.")
        return mainPage
    }

}