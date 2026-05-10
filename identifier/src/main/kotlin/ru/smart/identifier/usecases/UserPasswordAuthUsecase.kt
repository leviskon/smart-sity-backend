package ru.smart.identifier.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartUnauthorizedException
import ru.smart.common.TranslationService
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.identifier.dataproviders.postgres.entities.SmartUser
//import ru.smart.identifier.domain.dashboard.interfaces.DashboardRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.entities.response.auth.AuthResponse
import ru.smart.identifier.services.JWTService
import java.util.*

/**
 * {
 *    "userPhone": "string"
 *    "userEmail": "string",
 *    "password": "string"
 * }
 *
 * @date 22.06.2022
 * @author Savoskin
 *
 */
//TODO change method
@Service
class UserPasswordAuthUsecase(
    private val passwordEncoder: PasswordEncoder,
    private val translationService: TranslationService,
    private val userRepository: UserRepository,
    private val jwtService: JWTService,
    //private val dashboardRepository: DashboardRepository,
) {

    private val LOG = LogManager.getLogger(this::class.java)
    @Throws(SmartException::class)
    fun execute(
        userEmail: String?,
        userPhone: String?,
        password: String
    ): AuthResponse {

        LOG.info("Execute UserPasswordAuthUseCase for username: $userEmail")

        val userPhoneNumber = if (!userPhone.isNullOrEmpty()) {
            userPhone.replace("^(\\+7)|\\D+", "")
        } else {
            userPhone
        }

        val userOptional = getUserByPhoneOrEmail(
            userEmail = userEmail,
            userPhone = userPhoneNumber
        )
        if (!userOptional.isPresent) {
            throw SmartUnauthorizedException(translationService.translate("error.auth.invalid.credentials",
                translationService.translate("error.auth.invalid.credentials.detailed")))
        }

        val user = userOptional.get()

        if (user.userBlocked) {
            throw SmartUnauthorizedException(translationService.translate("error.auth.invalid.credentials",
                translationService.translate("error.auth.invalid.credentials.detailed")))
        }

        if (!passwordEncoder.matches(password, user.password)) {
            throw SmartUnauthorizedException(translationService.translate("error.auth.invalid.credentials",
                translationService.translate("error.auth.invalid.credentials.detailed")))
        }

        val authUserResponse = jwtService.getAuthTokens(user)
        // TODO: Временно для определения типа клиента АЗС
        val azsDashboardTypes = DashboardTypeEnum.getScreensaverVideoDashboardTypes()

        return AuthResponse(
            accessToken = authUserResponse.accessToken,
            refreshToken = authUserResponse.refreshToken,
            tokenType = authUserResponse.tokenType,
            expiresSeconds = authUserResponse.expiresSeconds,
            userUUID = authUserResponse.userUUID,
            groupName = user.groupName,
            userEmail = user.userEmail,
            userAvatarUUID = user.userAvatarUUID,
            isAzsClient = false, // dashboardRepository.hasUserDashboardsByDashboardTypes(user.userUUID, azsDashboardTypes),
            userFullName = user.fullName
        )
    }

    private fun getUserByPhoneOrEmail(userEmail: String?, userPhone: String?): Optional<SmartUser> {
        return if (userEmail != null) {
            userRepository.findByUserEmailAndUserDeletedFalse(userEmail)
        } else if (userPhone != null) {
            userRepository.findByUserPhoneAndUserDeletedFalse(userPhone)
        } else {
            Optional.empty()
        }
    }
}
