package ru.smart.identifier.usecases

import org.springframework.stereotype.Service
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartUnauthorizedException
import ru.smart.common.TranslationService
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.grpc.gen.AuthUserResponse
import ru.smart.identifier.services.JWTService
import java.util.*

@Service
class AuthAsUserUsecase(
    private val jwtService: JWTService,
    private val userRepository: UserRepository,
    private val translationService: TranslationService
    //private val permissionsClient: PermissionsClient,
) {

    fun execute(userUUID: UUID): AuthUserResponse {

        //permissionsClient.assertPermissions(entity = "AUTH", action = "AUTH_AS_USER")

        val userOptional = userRepository.findById(userUUID)

        if (!userOptional.isPresent) {
            throw SmartBadRequestException(translationService.translate("error.auth.invalid.credentials",
                translationService.translate("error.auth.invalid.credentials.detailed")))
        }

        val user = userOptional.get()

        if (user.userBlocked) {
            throw SmartUnauthorizedException(translationService.translate("error.auth.invalid.credentials",
                translationService.translate("error.auth.invalid.credentials.detailed")))
        }

        return jwtService.getAuthTokens(user)
    }

}
