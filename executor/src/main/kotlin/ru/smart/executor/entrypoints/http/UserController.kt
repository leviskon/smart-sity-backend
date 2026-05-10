package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpHeaders
import org.springframework.security.access.prepost.PreAuthorize
import ru.smart.executor.util.validation.RequestValidator
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.entities.request.user.*
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.user.*
import ru.smart.executor.services.UserService
import ru.smart.executor.entities.request.user.ChangeMyEmailRequest
import ru.smart.common.api.entities.EnumApiModel
import ru.smart.common.api.entities.ListApiModel
import ru.smart.executor.usecases.user.GetFileUserUsecase
import ru.smart.common.api.utils.toLocalDate
import ru.smart.executor.validators.date.DatesValidator
import ru.smart.common.api.utils.FileExtension
import javax.validation.Valid

@Tag(name = "User Management")
@RestController
@RequestMapping("/smart-city/api/v1/users")
@Validated
class UserController(
    private val userService: UserService,
    private val getFileUserUsecase: GetFileUserUsecase,
    private val validator: RequestValidator,
    private val datesValidator: DatesValidator,
) {
    private val LOG = LogManager.getLogger(this::class.java)


    @GetMapping("{uuid}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAnyAuthority('USER.UPDATE_BY_ADMIN')")
    @Operation(summary = "Get user by uuid", security = [SecurityRequirement(name = "bearerAuth")])
    fun getUser(
        @Parameter(
            description = "User UUID. Ex: 6102a10e-e695-4a73-88db-fd13996d9d25",
            required = true
        ) @PathVariable uuid: String,
        @RequestHeader header: HttpHeaders
    ): UserApiModel {
        LOG.info("Host ${header.host} has got GET 'Get user by uuid' request with uuid $uuid")
        val user = userService.getUser(uuid)
        LOG.info("Send response after get user by uuid.  UserApiModel: $user")
        return user
    }

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAnyAuthority('USER.UPDATE_BY_ADMIN')")
    @Operation(summary = "Get users", security = [SecurityRequirement(name = "bearerAuth")])
    fun getUsers(
        @ModelAttribute
        request: GetUsersPageApiRequest,
        @RequestHeader header: HttpHeaders
    ): PageResponseApiModel<UsersPageApiModel> {
        LOG.info("Host ${header.host} has got GET 'Get users' request")
        val users = userService.getUsers(request)
        LOG.info("Send response after get users. PageResponseApiModel<UserApiModel>: $users")
        return users
    }

    @PostMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAnyAuthority('USER.UPDATE_BY_ADMIN')")
    @Operation(summary = "Create user", security = [SecurityRequirement(name = "bearerAuth")])
    fun createUser(
        @Valid @RequestBody request: CreateUserApiRequest,
        @RequestHeader header: HttpHeaders
    ): UserApiModel {
        LOG.info("Host ${header.host} has got POST 'Create user' request with request $request")
        validator.validate(request)
        val user = userService.createUser(request)
        LOG.info("Send response after create user. UserApiModel: $user")
        return user
    }

    @PutMapping("{uuid}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAnyAuthority('USER.UPDATE_BY_ADMIN')")
    @Operation(summary = "Update userRequest", security = [SecurityRequirement(name = "bearerAuth")])
    fun updateUser(
        @Parameter(
            description = "User UUID. Ex: 6102a10e-e695-4a73-88db-fd13996d9d25",
            required = true
        ) @PathVariable uuid: String,
        @Valid @RequestBody request: UpdateUserApiRequest,
        @RequestHeader header: HttpHeaders
    ): UserApiModel {
        LOG.info("Host ${header.host} has got PUT 'Update user by uuid' request with request $request and uuid $uuid")
        return userService.updateUser(uuid, request)
    }

    @PutMapping("{uuid}/change-password", produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAnyAuthority('USER.CHANGE_PASSWORD_AS_USER', 'USER.CHANGE_PASSWORD_AS_ADMIN')")
    @Operation(summary = "Update user password by admin", security = [SecurityRequirement(name = "bearerAuth")])
    fun changePassword(
        @PathVariable uuid: String,
        @Valid @RequestBody requestPassword: UpdateUserPasswordApiRequest,
        @RequestHeader header: HttpHeaders
    ): UserApiModel {
        LOG.info("Host ${header.host} has got PUT 'changePassword' requestPassword with value $requestPassword")
        return userService.updateUserPassword(uuid, requestPassword)
    }

    @DeleteMapping("{uuid}/delete", produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAnyAuthority('USER.UPDATE_BY_ADMIN')")
    @Operation(summary = "Delete user by admin", security = [SecurityRequirement(name = "bearerAuth")])
    fun deleteUser(
        @PathVariable uuid: String,
        @RequestHeader header: HttpHeaders
    ): HttpStatus {
        LOG.info("Host ${header.host} has got PUT 'deleteUser'")
        userService.deleteUser(uuid)
        return HttpStatus.OK
    }

    @GetMapping("/user-file/{uuid}", produces = [MediaType.APPLICATION_JSON_VALUE])
    fun getDownloadHeaders(
        @PathVariable uuid: String
    ): ResponseEntity<String> {
        return getFileUserUsecase.execute(uuid)
    }

    @DeleteMapping("/delete-profile-content/{uuid}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAnyAuthority('USER.UPDATE')")
    @Operation(summary = "Delete profile content by UUID", security = [SecurityRequirement(name = "bearerAuth")])
    fun deleteProfileContent(
        @PathVariable uuid: String,
        @RequestHeader header: HttpHeaders
    ): HttpStatus {
        LOG.info("Host ${header.host} has got DELETE 'deleteProfileContent'")
        userService.deleteProfileContent(uuid)
        return HttpStatus.OK
    }

    @PostMapping("/logs", produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAnyAuthority('USER.UPDATE_ITSELF','USER.UPDATE_BY_ADMIN')")
    @Operation(summary = "Create user log", security = [SecurityRequirement(name = "bearerAuth")])
    fun createUserLog(
        @Valid @RequestBody request: CreateUserLogApiRequest,
        @RequestHeader header: HttpHeaders
    ): HttpStatus {
        LOG.info("Host ${header.host} has got POST 'Create user log' request: $request")
        userService.createUserLog(request)
        LOG.info("Send response after create user log. Response status: 200 OK.")
        return HttpStatus.OK
    }

    @GetMapping("/logs/{uuid}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    @Operation(summary = "Get user logs", security = [SecurityRequirement(name = "bearerAuth")])
    fun getUserLogs(
        @Parameter(
            description = "User UUID. Ex: 6102a10e-e695-4a73-88db-fd13996d9d25",
            required = true
        ) @PathVariable uuid: String,
        @Valid @ModelAttribute request: GetUserLogsPageRequest,
        @RequestHeader header: HttpHeaders
    ): PageResponseApiModel<UserLogApiModel> {
        LOG.info("Host ${header.host} has got GET 'Get user logs' request")
        datesValidator.validateEndDateMoreWhenStartDate(
            request.startDate?.toLocalDate(),
            request.endDate?.toLocalDate(),
            "endDate")
        return userService.getUserLogs(uuid, request)
    }

    @PutMapping("/me")
    @PreAuthorize("hasAuthority('USER.UPDATE')")
    @Operation(summary = "Update current user info", security = [SecurityRequirement(name = "bearerAuth")])
    fun updateMe(
        @ModelAttribute @Valid
        request: UpdateMeApiRequest,

        @RequestPart("avatarFile", required = false)
        @FileExtension(fieldName = "avatarFile", allowNull = true)
        avatarFile: MultipartFile? = null,

        @RequestHeader header: HttpHeaders
    ) : MeApiModel {
        LOG.info("Host ${header.host} has got PATCH 'Update me request' with request: $request, fileName: ${avatarFile?.name}")
        val me = userService.updateMe(request, avatarFile)
        LOG.info("Send response after update me. MeApiModel: $me")
        return me
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('USER.READ')")
    @Operation(summary = "Get current user info", security = [SecurityRequirement(name = "bearerAuth")])
    fun getMe(
        @RequestHeader header: HttpHeaders
    ) : MeApiModel {
        LOG.info("Host ${header.host} has got Get 'Get me request'")
        val me = userService.getMe()
        LOG.info("Send response after get me. MeApiModel: $me")
        return me
    }

    @PostMapping("/me/reset-email")
    @PreAuthorize("hasAuthority('USER.UPDATE')")
    @Operation(summary = "Request to reset email of current user", security = [SecurityRequirement(name = "bearerAuth")])
    fun resetMyEmail(
        @RequestBody @Valid request: ResetMyEmailRequest,
        @RequestHeader header: HttpHeaders
    ) : HttpStatus {
        LOG.info("Host ${header.host} has got POST 'Reset email of current user' with request: $request")
        userService.resetMeEmail(request)
        LOG.info("Send response after send reset email command. Response status: 200(OK)")
        return HttpStatus.OK
    }

    @PutMapping("/me/change-email")
    @PreAuthorize("hasAuthority('USER.UPDATE')")
    @Operation(summary = "Change email of current user", security = [SecurityRequirement(name = "bearerAuth")])
    fun changeMyEmail(
        @RequestBody @Valid request: ChangeMyEmailRequest,
        @RequestHeader header: HttpHeaders
    ) : MeApiModel {
        LOG.info("Host ${header.host} has got PUT 'Change email of current user' with request: $request")
        val meApiModel = userService.changeMyEmail(request)
        LOG.info("Send response after change email of current user. Response: $meApiModel")
        return meApiModel
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('USER.READ')")
    @Operation(summary = "Get user roles", security = [SecurityRequirement(name = "bearerAuth")])
    fun getUserRoles(
        @RequestHeader header: HttpHeaders
    ) : ListApiModel<EnumApiModel<UserGroupEnum>> {
        LOG.info("Host ${header.host} has got GET 'Get user roles'")
        val userRoles = userService.getUserRoles()
        LOG.info("Send response after get user roles for request. Response: $userRoles")
        return userRoles
    }
}
