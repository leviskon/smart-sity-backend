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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import ru.smart.executor.entities.request.schedule.AddScheduleToDashboardsRequest
import ru.smart.executor.entities.request.schedule.CreateScheduleModeRequest
import ru.smart.executor.entities.request.schedule.CreateScheduleRequest
import ru.smart.executor.entities.request.schedule.DeleteScheduleModesRequest
import ru.smart.executor.entities.request.schedule.DeleteSchedulesRequest
import ru.smart.executor.entities.request.schedule.GetSchedulePageRequest
import ru.smart.executor.entities.response.schedule.ScheduleApiModel
import ru.smart.executor.entities.response.schedule.ScheduleDetailApiModel
import ru.smart.executor.entities.response.schedule.ScheduleModeApiModel
import ru.smart.executor.entities.request.schedule.UpdateScheduleRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.services.ScheduleService
import javax.validation.Valid

@RestController
@RequestMapping("/smart-city/api/v1/schedules")
@Validated
@PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
class ScheduleController(
    private val scheduleService: ScheduleService,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @PostMapping
    @Operation(summary = "Create a new schedule")
    fun createSchedule(
        @Valid @RequestBody request: CreateScheduleRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<ScheduleApiModel> {
        logger.info("Host ${header.host} has got POST 'Create schedule' request: $request")
        val scheduleResponse = scheduleService.createSchedule(request)
        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{scheduleUUID}")
            .buildAndExpand(scheduleResponse.scheduleUUID)
            .toUri()
        logger.info("Send response after created schedule. ScheduleApiModel: $scheduleResponse. Location: $location")
        return ResponseEntity.created(location).body(scheduleResponse)
    }

    @PutMapping("/{scheduleUUID}")
    @Operation(summary = "Update a schedule by UUID")
    fun updateSchedule(
        @PathVariable scheduleUUID: String,
        @Valid @RequestBody request: UpdateScheduleRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<ScheduleApiModel> {
        logger.info("Host ${header.host} has got PUT 'Update schedule' for scheduleUUID: $scheduleUUID with request $request")
        val scheduleResponse = scheduleService.updateSchedule(scheduleUUID, request)
        logger.info("Send response after update schedule. ScheduleApiModel: $scheduleResponse")
        return ResponseEntity.ok(scheduleResponse)
    }

    @GetMapping("/{scheduleUUID}")
    @Operation(summary = "Get a schedule by UUID")
    fun getSchedule(
        @PathVariable scheduleUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<ScheduleDetailApiModel> {
        logger.info("Host ${header.host} has got GET 'Get schedule' for scheduleUUID: $scheduleUUID")
        val scheduleResponse = scheduleService.getSchedule(scheduleUUID)
        logger.info("Send response after get schedule. ScheduleDetailApiModel: $scheduleResponse")
        return ResponseEntity.ok(scheduleResponse)
    }

    @GetMapping
    @Operation(summary = "Get a paginated list of schedules")
    fun getSchedules(
        @Valid @ModelAttribute request: GetSchedulePageRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<PageResponseApiModel<ScheduleApiModel>> {
        logger.info("Host ${header.host} has got GET 'Get schedules' for request: $request")
        val page = scheduleService.getSchedules(request)
        logger.info("Send response after get schedules request param: $request. PageResponseApiModel<ScheduleApiModel>: $page")
        return ResponseEntity.ok(page)
    }

    @DeleteMapping
    @Operation(summary = "Delete multiple schedules by UUIDs")
    fun deleteSchedules(
        @RequestBody request: DeleteSchedulesRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Unit> {
        logger.info("Host ${header.host} has got DELETE 'Delete schedules' for request: $request")
        scheduleService.deleteSchedules(request)
        logger.info("Send response after delete schedules for scheduleUUIDs: $request. Response status: 204(NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/{scheduleUUID}/modes")
    @Operation(summary = "Create a mode for a schedule by its UUID")
    fun createScheduleMode(
        @PathVariable scheduleUUID: String,
        @Valid @RequestBody request: CreateScheduleModeRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<ScheduleModeApiModel> {
        logger.info("Host ${header.host} has got POST 'Create schedule mode' for scheduleUUID: $scheduleUUID with request $request")
        val scheduleModeResponse = scheduleService.createScheduleMode(scheduleUUID, request)
        val location = ServletUriComponentsBuilder
            .fromCurrentContextPath()
            .path("/smart-city/api/v1/schedules/{scheduleUUID}")
            .buildAndExpand(scheduleUUID)
            .toUri()
        logger.info("Send response after created schedule mode. ScheduleApiModel: $scheduleModeResponse. Location: $location")
        return ResponseEntity.created(location).body(scheduleModeResponse)
    }

    @DeleteMapping("/{scheduleUUID}/modes")
    @Operation(summary = "Delete multiple modes from a schedule")
    fun deleteScheduleModes(
        @PathVariable scheduleUUID: String,
        @RequestBody request: DeleteScheduleModesRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Unit> {
        logger.info("Host ${header.host} has got DELETE 'Delete schedule modes' for scheduleUUID: $scheduleUUID with request $request")
        scheduleService.deleteScheduleModes(scheduleUUID, request)
        logger.info("Send response after delete schedule modes for scheduleUUID: $scheduleUUID and modeUUIDs: $request. Response status: 204(NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/{scheduleUUID}/dashboards")
    @Operation(summary = "Upsert a schedule for multiple dashboards")
    fun addScheduleToDashboards(
        @PathVariable scheduleUUID: String,
        @Valid @RequestBody request: AddScheduleToDashboardsRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Unit> {
        logger.info("Host ${header.host} has got POST 'Upsert schedule to the dashboards' for scheduleUUID: $scheduleUUID with request $request")
        scheduleService.addScheduleToDashboards(scheduleUUID, request)
        logger.info("Send response after upsert schedule with scheduleUUID: $scheduleUUID to dashboardUUIDs: $request. Response status: 200(OK)")
        return ResponseEntity.ok().build()
    }
}