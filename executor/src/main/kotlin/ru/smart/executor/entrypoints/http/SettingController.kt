package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import ru.smart.executor.entities.request.setting.CreateDashboardSettingApiRequest
import ru.smart.executor.entities.request.setting.CreateSettingApiRequest
import ru.smart.executor.entities.request.setting.UpdateSettingRequest
import ru.smart.executor.entities.request.setting.UpdatedDashboardSettingApiRequest
import ru.smart.executor.entities.response.setting.SettingDetailsApiModel
import ru.smart.executor.services.SettingService
import ru.smart.executor.util.validation.RequestValidator
import ru.smart.common.api.utils.FileExtension
import ru.smart.executor.validators.annotations.video.VideoCodec
import java.util.UUID
import javax.validation.Valid
import javax.validation.constraints.NotNull

@RestController
@RequestMapping("/smart-city/api/v1/dashboard-settings")
@Validated
class SettingController(
    private val settingService: SettingService,
    private val validator: RequestValidator,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @PostMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Create new dashboard setting", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.CREATE')")
    fun createSetting(
        @RequestBody @Valid request: CreateSettingApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : SettingDetailsApiModel {

        logger.info("Host ${header.host} has got POST 'Create dashboard setting' request with request $request")
        validator.validate(request)
        val setting = settingService.createSetting(request)
        logger.info("Send response after create dashboard setting. SettingApiModel: $setting")
        return setting

    }

    @PutMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Update dashboard setting", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE')")
    fun updateDashboardSetting(
        @RequestBody @Valid request: UpdateSettingRequest,
        @RequestHeader header: HttpHeaders,
    ) : SettingDetailsApiModel {

        logger.info("Host ${header.host} has got PUT 'Update dashboard setting' request with request $request")
        validator.validate(request)
        val setting = settingService.updateSetting(request)
        logger.info("Send response after update dashboard setting. SettingApiModel: $setting")
        return setting

    }

    @GetMapping("/{settingUUID}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get dashboard setting by setting UUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getDashboardSetting(
        @PathVariable settingUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : SettingDetailsApiModel {

        logger.info("Host ${header.host} has got GET 'Get dashboard setting' request with UUID: $settingUUID")
        val setting = settingService.getSetting(settingUUID)
        logger.info("Send response after get dashboard setting. SettingApiModel: $setting")
        return setting

    }

    @DeleteMapping("/{settingUUID}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Delete dashboard setting by setting UUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE')")
    fun deleteDashboardSetting(
        @PathVariable settingUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {

        logger.info("Host ${header.host} has got DELETE 'Delete dashboard setting' request with UUID: $settingUUID")
        settingService.deleteSetting(settingUUID)
        logger.info("Send response after Delete dashboard setting with http status 204.")
        return ResponseEntity.noContent().build()

    }

    @PostMapping("/petrol-station-video",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Create petrol video setting", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.CREATE')")
    fun createPetrolVideoSetting(
        @RequestParam("dashboardUUID", required = true)
        dashboardUUID: UUID,

        @RequestPart("uploadFile", required = true)
        @NotNull
        @FileExtension(fieldName = "uploadFile", extensions = FileExtension.FileType.VIDEO)
        @VideoCodec(fieldName = "uploadFile")
        uploadFile: MultipartFile,

        @RequestHeader header: HttpHeaders,
    ) : SettingDetailsApiModel {
        logger.info("Host ${header.host} has got POST 'Create petrol video setting' for dashboard with UUID: $dashboardUUID")
        val newPetrolVideoSetting = settingService.createPetrolVideoSetting(dashboardUUID, uploadFile)
        logger.info("Send response after create dashboard petrol video setting. SettingDetailsApiModel: $newPetrolVideoSetting")
        return newPetrolVideoSetting
    }

    @PutMapping("/{settingUUID}/petrol-station-video",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Update petrol video setting", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE')")
    fun updatePetrolVideoSetting(
        @PathVariable("settingUUID")
        settingUUID: UUID,

        @RequestPart("uploadFile", required = true)
        @NotNull
        @FileExtension(fieldName = "uploadFile", extensions = FileExtension.FileType.VIDEO)
        uploadFile: MultipartFile,

        @RequestHeader header: HttpHeaders,
    ) : SettingDetailsApiModel {
        logger.info("Host ${header.host} has got POST 'Create petrol video setting' by settingUUID: $settingUUID")
        val petrolVideoSetting = settingService.updatePetrolVideoSetting(settingUUID, uploadFile)
        logger.info("Send response after update petrol video setting. SettingDetailsApiModel: $petrolVideoSetting")
        return petrolVideoSetting
    }

    @PutMapping("/{dashboardUUID}/editable", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Update dashboard settings list by dashboard UUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE')")
    fun updateDashboardSettings(
        @PathVariable dashboardUUID: String,
        @RequestBody @Valid request: List<UpdateSettingRequest>,
        @RequestHeader header: HttpHeaders,
    ) : List<SettingDetailsApiModel> {

        logger.info("Host ${header.host} has got PUT 'Update settings list' by dashboard UUID: $dashboardUUID " +
                "request with request $request")
        validator.validate(request)
        val settings = settingService.updateSettings(request, dashboardUUID)
        logger.info("Send response after update settings list. SettingApiModel list: $settings")
        return settings

    }

    @PutMapping("/{dashboardUUID}/dashboard-setting-list", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Update dashboard settings list by dashboard UUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE')")
    fun updateDashboardSettingList(
        @PathVariable dashboardUUID: String,
        @RequestBody @Valid request: List<UpdatedDashboardSettingApiRequest>,
        @RequestHeader header: HttpHeaders,
    ) : List<SettingDetailsApiModel> {
        logger.info("Host ${header.host} has got PUT 'Update dashboard setting list' for dashboard with UUID: $dashboardUUID, " +
                "request: $request")
        val settings = settingService.updateDashboardSettingList(request, dashboardUUID)
        logger.info("Send response after update dashboard setting list. SettingDetailsApiModel list: $settings")
        return settings
    }

    @PostMapping("/{dashboardUUID}/dashboard-setting-list", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Create dashboard setting list by dashboard UUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE')")
    fun createDashboardSettingList(
        @PathVariable dashboardUUID: String,
        @RequestBody @Valid request: List<CreateDashboardSettingApiRequest>,
        @RequestHeader header: HttpHeaders,
    ) : List<SettingDetailsApiModel> {
        logger.info("Host ${header.host} has got POST 'Create dashboard setting list' for dashboard with UUID: $dashboardUUID, " +
                "request: $request")
        val settings = settingService.createDashboardSettingList(request, dashboardUUID)
        logger.info("Send response after create dashboard setting list. SettingDetailsApiModel list: $settings")
        return settings
    }
}