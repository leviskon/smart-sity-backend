package ru.smart.identifier.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.identifier.entities.response.user.MeApiModel
import ru.smart.identifier.util.toMeApiModel

@Service
class GetMeUsecase(
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : MeApiModel {
        val user = getUserFromContextUsecase.execute()
        logger.info("GetMeUsecase executing for user: $user")

        return user.toMeApiModel()
    }
}