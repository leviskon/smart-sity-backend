package ru.smart.identifier.usecases.user

import org.joda.time.DateTime
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.identifier.dataproviders.postgres.entities.SmartUserLog
import ru.smart.identifier.dataproviders.postgres.repository.UserLogRepository
import ru.smart.identifier.entities.request.user.CreateUserLogApiRequest
import java.sql.Timestamp
import java.util.*

//TODO check permission
/**
 * �������� ������������
 * @date 12.10.2022
 * @author Savoskin
 */
@Service
class CreateUserLogUsecase(
    private val userLogRepository: UserLogRepository
) {

    @Throws(SmartException::class)
    fun execute(request: CreateUserLogApiRequest) {

        val userLogToCreate = SmartUserLog(
            logUUID  = UUID.randomUUID(),
            logUserUUID = request.userUUID,
            logPayload = request.logPayload,
            logEventType = request.logEventType,
            logCreated = Timestamp(DateTime.now().millis)
        )
        userLogRepository.save(userLogToCreate)
    }
}
