package ru.smart.identifier.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartUnauthorizedException
import ru.smart.common.TranslationService
//import ru.smart.identifier.domain.dashboard.interfaces.DashboardRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.entities.response.auth.AuthDashboardApiResponse
import ru.smart.identifier.services.JWTService
import java.util.*

/**
 * {
 *    "dashboardCode": "string",
 *    "password": "string"
 * }
 *
 * @date 12.09.2024
 * @author Savoskin
 *
 */
//TODO new method
@Service
class DashboardPasswordAuthUsecase(
    private val passwordEncoder: PasswordEncoder,
    private val translationService: TranslationService,
    private val userRepository: UserRepository,
    //private val dashboardRepository: DashboardRepository,
    private val jwtService: JWTService
) {

    private val LOG = LogManager.getLogger(this::class.java)
    @Throws(SmartException::class)
    fun execute(
        dashboardCode: String,
        password: String
    ): AuthDashboardApiResponse {

        LOG.info("Execute DashboardPasswordAuthUsecase for dashboardCode: $dashboardCode")

        //val dashboardOptional = dashboardRepository.findByDashboardCodeAndDashboardDeletedFalse(dashboardCode)

        //if (!dashboardOptional.isPresent) {
        //    throw SmartUnauthorizedException(translationService.translate("error.auth.invalid.credentials",
        //        translationService.translate("error.auth.invalid.credentials.detailed")))
        //}

        //val dashboard = dashboardOptional.get()
        val userOptional = userRepository.findByUserUUIDAndUserDeletedFalse(UUID.randomUUID())

        if (!userOptional.isPresent) {
            throw SmartUnauthorizedException(translationService.translate("error.auth.invalid.credentials",
                translationService.translate("error.auth.invalid.credentials.detailed")))
        }

        val user = userOptional.get()

        if (!passwordEncoder.matches(password, user.password)) {
            throw SmartUnauthorizedException(translationService.translate("error.auth.invalid.credentials",
                translationService.translate("error.auth.invalid.credentials.detailed")))
        }

        val authUserResponse = jwtService.getAuthTokens(user)
        return AuthDashboardApiResponse(
            accessToken = authUserResponse.accessToken,
            refreshToken = authUserResponse.refreshToken,
            tokenType = authUserResponse.tokenType,
            expiresSeconds = authUserResponse.expiresSeconds,
            userUUID = authUserResponse.userUUID,
            dashboardUUID = "" //dashboard.dashboardUUID.toString()
        )
    }

}
