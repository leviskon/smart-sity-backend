package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.smart.executor.entities.request.solution.CreateSolutionApiRequest
import ru.smart.executor.entities.request.solution.SolutionPageApiRequest
import ru.smart.executor.entities.request.solution.UpdateSolutionApiRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.solution.SolutionApiModel
import ru.smart.executor.entities.response.solution.SolutionDetailApiModel
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.executor.entities.request.solution.PublishSolutionApiRequest
import ru.smart.executor.entities.request.solution.DeleteSolutionsRequest
import ru.smart.executor.entities.response.solution.PublishedSolutionDetailApiModel
import ru.smart.executor.services.SolutionService
import javax.validation.Valid

@PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
@RestController
@RequestMapping("/smart-city/api/v1/solutions")
@Validated
class SolutionController(
    private val solutionService: SolutionService,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @PostMapping
    @Operation(summary = "Create a new solution")
    fun createSolution(
        @Valid @RequestBody request: CreateSolutionApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<SolutionApiModel> {
        logger.info("Host ${header.host} has got POST 'Create solution' request: $request")
        val solutionResponse = solutionService.createSolution(request)
        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{solutionUUID}")
            .buildAndExpand(solutionResponse.solutionUUID)
            .toUri()
        logger.info("Send response after created solution. SolutionApiModel: $solutionResponse. Location: $location")
        return ResponseEntity.created(location).body(solutionResponse)
    }

    @GetMapping
    @Operation(summary = "Get a paginated list of solutions")
    fun getSolutions(
        @Valid @ModelAttribute request: SolutionPageApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<PageResponseApiModel<SolutionApiModel>> {
        logger.info("Host ${header.host} has got GET 'Get solutions' request param: $request")
        val page = solutionService.getSolutions(request)
        logger.info("Send response after get solutions request param: $request. PageResponseApiModel<SolutionApiModel>: $page")
        return ResponseEntity.ok(page)
    }

    @GetMapping("/{solutionUUID}")
    @Operation(summary = "Get a solution by UUID")
    fun getSolution(
        @PathVariable solutionUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<SolutionDetailApiModel> {
        logger.info("Host ${header.host} has got GET 'Get solution' for solutionUUID: $solutionUUID")
        val solutionDetailResponse = solutionService.getSolution(solutionUUID.toUUID())
        logger.info("Send response after get solution. SolutionDetailApiModel: $solutionDetailResponse")
        return ResponseEntity.ok(solutionDetailResponse)
    }

    @PutMapping("/{solutionUUID}")
    @Operation(summary = "Update a solution by UUID")
    fun updateSolution(
        @PathVariable solutionUUID: String,
        @Valid @RequestBody request: UpdateSolutionApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<SolutionDetailApiModel> {
        logger.info("Host ${header.host} has got PUT 'Update solution' for solutionUUID: $solutionUUID with request: $request")
        val solutionUpdatedRetailResponse = solutionService.updateSolution(solutionUUID, request)
        logger.info("Send response after update solution. SolutionDetailApiModel: $solutionUpdatedRetailResponse")
        return ResponseEntity.ok(solutionUpdatedRetailResponse)
    }

    @DeleteMapping
    @Operation(summary = "Delete multiple solutions by UUIDs")
    fun deleteSolutions(
        @RequestBody request: DeleteSolutionsRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got DELETE 'Delete solutions' for solutionUUIDs: $request")
        solutionService.deleteSolutions(request)
        logger.info("Send response after delete solutions for solutionUUIDs: $request. Response status: 204(NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

    @DeleteMapping("/{solutionUUID}")
    @Operation(summary = "Delete a solution by UUID")
    fun deleteSolution(
        @PathVariable solutionUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got DELETE 'Delete solution' for solutionUUID: $solutionUUID")
        solutionService.deleteSolution(solutionUUID)
        logger.info("Send response after delete solution for solutionUUID: $solutionUUID. Response status: 204(NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/{solutionUUID}")
    @Operation(summary = "Add a solution to the dashboards")
    fun publishSolution(
        @PathVariable solutionUUID: String,
        @RequestBody request: PublishSolutionApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got POST 'Publish a solution on the dashboards' for solutionUUID: $solutionUUID with request: $request")
        solutionService.publishSolution(solutionUUID, request)
        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/published-solutions")
            .buildAndExpand()
            .toUri()
        logger.info("Send response after publish a solution on the dashboards for solutionUUID: $solutionUUID. " +
                "Response status: 201(CREATED). Location: $location")
        return ResponseEntity.created(location).build()
    }

    @GetMapping("/{solutionUUID}/published-solutions")
    @Operation(summary = "Get the published version of a solution by id")
    fun getPublishedSolution(
        @PathVariable solutionUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<PublishedSolutionDetailApiModel> {
        logger.info("Host ${header.host} has got GET 'Get a published solution' for solutionUUID: $solutionUUID")
        val publishedSolution = solutionService.getPublishedSolution(solutionUUID.toUUID())
        logger.info("Send response after get published solution. PublishedSolutionDetailApiModel: $publishedSolution")
        return ResponseEntity.ok().body(publishedSolution)
    }
}

