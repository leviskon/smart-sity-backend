package ru.smart.identifier.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.smart.identifier.entities.response.auth.AuthResponse
import ru.smart.identifier.entities.response.auth.LogoutResponse
import ru.smart.identifier.util.validation.RequestValidator
import org.apache.logging.log4j.LogManager
import org.springframework.security.access.prepost.PreAuthorize
import ru.smart.identifier.entities.request.auth.*
import ru.smart.identifier.entities.request.user.CreateUserApiRequest
import ru.smart.identifier.entities.response.auth.AuthDashboardApiResponse
import ru.smart.identifier.entities.response.user.UserApiModel
import ru.smart.identifier.services.AuthenticationService
import ru.smart.jwt.authentication.UserAuthModel
import java.util.*
import javax.validation.Valid

@RestController
@RequestMapping("/smart-city/api/v1/auth/")
class AuthController(
    private val authService: AuthenticationService,
    private val validator: RequestValidator
) {
    private val LOG = LogManager.getLogger(this::class.java)

    @PostMapping("password", produces = ["application/json"])
    fun passwordAuth(@Valid @RequestBody request: PasswordAuthRequest, @RequestHeader header: HttpHeaders): AuthResponse {
        LOG.info("Host ${header.host} has got POST 'password' request with body $request")
       // validator.validate(request)
        val auth = authService.passwordAuth(
            userEmail = request.userEmail,
            userPhone = request.userPhone,
            password = request.password
        )
        LOG.info("Send response after password auth. AuthResponse: $auth")
        return auth
    }

    @PostMapping("password-dashboard", produces = ["application/json"])
    fun passwordDashboardAuth(
        @Valid @RequestBody request: PasswordDashboardAuthRequest,
        @RequestHeader header: HttpHeaders
    ): AuthDashboardApiResponse {
        LOG.info("Host ${header.host} has got POST 'password' request with body $request")
        val auth = authService.passwordDashboardAuth(
            dashboardCode = request.dashboardCode,
            password = request.dashboardPassword
        )
        LOG.info("Send response after password dashboard auth. AuthDashboardApiResponse: $auth")
        return auth
    }

    @PostMapping("refresh", produces = ["application/json"])
    fun refreshAuth(
        @Valid @RequestBody request: RefreshAuthRequest,
        @RequestHeader header: HttpHeaders
    ): AuthResponse {
        LOG.info("Host ${header.host} has got POST 'refresh' request with body $request")
        validator.validate(request)
        val auth = authService.refreshAuth(request.refreshToken)
        LOG.info("Send response after refresh auth. AuthResponse: $auth")
        return auth
    }

    @PostMapping("reset-password", produces = ["application/json"])
    fun resetPassword(
        @Valid @RequestBody request: ResetPasswordApiRequest,
        @RequestHeader header: HttpHeaders
    ): HttpStatus {
        LOG.info("Host ${header.host} has got POST 'resetPassword' request with body $request")
        validator.validate(request)
        authService.resetPassword(request.userEmail)
        LOG.info("Reset password successfully finished")
        return HttpStatus.OK
    }

    @PostMapping("change-password", produces = ["application/json"])
    fun changePasswordByReset(
        @Valid @RequestBody request: ChangeResetPasswordRequest,
        @RequestHeader header: HttpHeaders
    ): UserAuthModel {
        LOG.info("Host ${header.host} has got POST 'changePasswordByReset'")
        val model = authService.changePasswordByReset(request.token, request.newPassword)
        LOG.info("Change reset password successfully finished")
        return model
    }

    @PostMapping("auth-as-user/{userUUID}", produces = ["application/json"])
    @PreAuthorize("hasAuthority('AUTH.AUTH_AS_USER')")
    @Operation(summary = "Auth as user")
    fun authAsUser(
        @Parameter(
            description = "UUID of user for which need auth",
            required = true
        ) @PathVariable userUUID: UUID
    ): AuthResponse {
        LOG.info("Received 'authAsUser' request user userUUID=$userUUID")
        return authService.authAsUser(userUUID)
    }

    @PostMapping("logout", produces = ["application/json"])
    fun logout(
        @Valid @RequestBody request: LogoutByRefreshTokenRequest,
        @RequestHeader header: HttpHeaders
    ): LogoutResponse {
        LOG.info("Host ${header.host} has got POST 'logout' request with body $request")
        authService.logoutByRefreshToken(request.refreshToken)
        LOG.info("Send response after logout")
        return LogoutResponse("Successfully revoke token")
    }

    @PostMapping("/register", produces = ["application/json"])
    @Operation(summary = "Register user")
    fun registerUser(
        @Valid @RequestBody request: RegisterUserApiRequest,
        @RequestHeader header: HttpHeaders
    ): UserApiModel {
        LOG.info("Host ${header.host} has got POST 'Create user' request with request $request")
        validator.validate(request)
        val user = authService.registerUser(request)
        LOG.info("Send response after create user. UserApiModel: $user")
        return user
    }

    @PostMapping("/register-mobile", produces = ["application/json"])
    @Operation(summary = "Register user")
    fun registerMobileUser(
        @Valid @RequestBody request: CreateUserApiRequest,
        @RequestHeader header: HttpHeaders
    ): UserApiModel {
        LOG.info("Host ${header.host} has got POST 'Create mobile user' request with request $request")
        validator.validate(request)
        val user = authService.registerMobileUser(request)
        LOG.info("Send response after create user. UserApiModel: $user")
        return user
    }

    @PostMapping("confirm-register", produces = ["application/json"])
    @Operation(summary = "Confirm register")
    fun confirmRegisterUser(
        @Valid @RequestBody request: RefreshAuthRequest,
        @RequestHeader header: HttpHeaders
    ): AuthResponse {
        LOG.info("Host ${header.host} has got POST 'confirmRegisterUser'")
        val model = authService.confirmRegisterUser(request.refreshToken)
        LOG.info("Confirm register user successfully finished")
        return model
    }

    @PostMapping("confirm-register-mobile", produces = ["application/json"])
    @Operation(summary = "Confirm register mobile")
    fun confirmRegisterMobileUser(
        @Valid @RequestBody request: ConfirmRegisterMobileRequest,
        @RequestHeader header: HttpHeaders
    ): AuthResponse {
        LOG.info("Host ${header.host} has got POST 'confirmRegisterMobileUser'")
        val model = authService.confirmRegisterMobileUser(request.userPhone, request.userCode)
        LOG.info("Confirm register user successfully finished")
        return model
    }
}
