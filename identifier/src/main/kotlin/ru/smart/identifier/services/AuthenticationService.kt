package ru.smart.identifier.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.identifier.entities.request.auth.RegisterUserApiRequest
import ru.smart.identifier.entities.request.user.CreateUserApiRequest
import ru.smart.identifier.entities.response.auth.AuthDashboardApiResponse
import ru.smart.identifier.entities.response.auth.AuthResponse
import ru.smart.identifier.entities.response.user.UserApiModel
import ru.smart.identifier.usecases.AuthAsUserUsecase
import ru.smart.identifier.usecases.ChangePasswordByTokenUsecase
import ru.smart.identifier.usecases.DashboardPasswordAuthUsecase
import ru.smart.identifier.usecases.LogoutByRefreshTokenUsecase
import ru.smart.identifier.usecases.RefreshTokenAuthUsecase
import ru.smart.identifier.usecases.ResetPasswordUsecase
import ru.smart.identifier.usecases.UnblockBySmsUsecase
import ru.smart.identifier.usecases.UnblockByTokenUsecase
import ru.smart.identifier.usecases.UserPasswordAuthUsecase
import ru.smart.identifier.usecases.user.RegisterMobileUserUsecase
import ru.smart.identifier.usecases.user.RegisterUserUsecase
import ru.smart.identifier.util.toApiModel
import ru.smart.jwt.authentication.UserAuthModel
import java.util.*

@Service
class AuthenticationService(
    private val userPasswordAuthUsecase: UserPasswordAuthUsecase,
    private val dashboardPasswordAuthUsecase: DashboardPasswordAuthUsecase,
    private val refreshTokenAuthUsecase: RefreshTokenAuthUsecase,
    private val resetPasswordUsecase: ResetPasswordUsecase,
    private val changePasswordByTokenUsecase: ChangePasswordByTokenUsecase,
    private val logoutByRefreshTokenUsecase: LogoutByRefreshTokenUsecase,
    private val authAsUserUsecase: AuthAsUserUsecase,
    private val unblockByTokenUsecase: UnblockByTokenUsecase,
    private val registerUserUsecase: RegisterUserUsecase,
    private val registerMobileUserUsecase: RegisterMobileUserUsecase,
    private val unblockBySmsUsecase: UnblockBySmsUsecase
) {
    private val LOG = LogManager.getLogger(this::class.java)

    fun passwordAuth(
        userEmail: String?,
        userPhone: String?,
        password: String
    ): AuthResponse {
        //METRIC.send("password-auth-count", 1)
        LOG.info("Try to auth with username $userEmail userPhone $userPhone")
        return userPasswordAuthUsecase.execute(
            userEmail = userEmail,
            userPhone = userPhone,
            password = password
        )
    }

    fun passwordDashboardAuth(
        dashboardCode: String,
        password: String
    ): AuthDashboardApiResponse {
        //METRIC.send("password-dashboard-auth-count", 1)
        LOG.info("Try to auth with dashboardCode $dashboardCode password $password")
        return dashboardPasswordAuthUsecase.execute(
            dashboardCode = dashboardCode,
            password = password
        )
    }

    fun refreshAuth(refreshToken: String): AuthResponse {
        LOG.info("Try to auth with refreshToken $refreshToken")
        return refreshTokenAuthUsecase.execute(refreshToken).toApiModel()
    }

    fun resetPassword(userEmail: String) {
        LOG.info("Try to reset password with email $userEmail")
        resetPasswordUsecase.execute(userEmail)
    }

    fun changePasswordByReset(token: String, password: String): UserAuthModel {
        return changePasswordByTokenUsecase.execute(token, password)
    }

    fun logoutByRefreshToken(refreshToken: String) {
        logoutByRefreshTokenUsecase.execute(refreshToken)
    }

    fun authAsUser(uuid: UUID): AuthResponse {
        return authAsUserUsecase.execute(uuid).toApiModel()
    }

    fun registerUser(request: RegisterUserApiRequest): UserApiModel {
        return registerUserUsecase.execute(request)
    }

    fun registerMobileUser(request: CreateUserApiRequest): UserApiModel {
        return registerMobileUserUsecase.execute(request)
    }

    fun confirmRegisterUser(resetToken: String): AuthResponse {
        return unblockByTokenUsecase.execute(resetToken)
    }

    fun confirmRegisterMobileUser(userPhone: String, userCode: String): AuthResponse {
        return unblockBySmsUsecase.execute(userPhone, userCode)
    }

}
