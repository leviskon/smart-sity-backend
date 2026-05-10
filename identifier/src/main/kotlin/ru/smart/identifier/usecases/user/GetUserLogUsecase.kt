package ru.smart.identifier.usecases.user

import org.springframework.stereotype.Service
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.identifier.dataproviders.postgres.repository.UserLogRepository
import ru.smart.identifier.entities.request.user.GetUserLogsPageRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.identifier.entities.response.user.UserLogApiModel
import ru.smart.common.api.utils.toEndTimestamp
import ru.smart.common.api.utils.toLocalDate
import ru.smart.common.api.utils.toLocalDateTimeString
import ru.smart.common.api.utils.toStartTimestamp
import ru.smart.identifier.util.getPageRequest
import ru.smart.identifier.util.getPageResponseApiModel

//TODO check permission
/**
 * ��������� ������ �� ������� �������������
 * @date 12.10.2022
 * @author Savoskin
 */
@Service
class GetUserLogUsecase(
    private val userLogRepository: UserLogRepository
) {

    fun execute(
        userUUID: String,
        request: GetUserLogsPageRequest
    ): PageResponseApiModel<UserLogApiModel> {

        val allowedFields = getAllowedSortablePageFields()
        val pageable = request.getPageRequest(allowedFields, "logUUID")

        val userLogsPage = userLogRepository.findUserLogPage(
            userUUID.toUUID(),
            request.search?.lowercase(),
            request.logEventType,
            request.startDate?.toLocalDate()?.toStartTimestamp(),
            request.endDate?.toLocalDate()?.toEndTimestamp(),
            pageable
        )

        val items = userLogsPage.content.map { UserLogApiModel(
            logEventType = it.logEventType,
            logPayload = it.logPayload,
            logCreated = it.logCreated.toLocalDateTimeString()
        )}

        return userLogsPage.getPageResponseApiModel(items)
    }

    fun getAllowedSortablePageFields() : Set<String>{
        return setOf(
            "logUUID",
            "logEventType",
            "logPayload",
            "logCreated",
        )
    }
}
