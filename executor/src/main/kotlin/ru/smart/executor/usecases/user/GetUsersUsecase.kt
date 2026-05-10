package ru.smart.executor.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.grpc.gen.ABACPermissionObjectMsg
import ru.smart.common.permission.PermissionsClient
import ru.smart.executor.dataproviders.postgres.repository.UserRepository
import ru.smart.executor.entities.request.user.GetUsersPageApiRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.user.UsersPageApiModel
import ru.smart.executor.util.convert.toApiModel
import ru.smart.executor.util.page.getPageRequest
import ru.smart.executor.util.page.getPageResponseApiModel

/**
 * Получение списка пользователей
 *
 * @date 22.06.2022
 * @author Savoskin
 */
@Service
class GetUsersUsecase(
    private val permissionsClient: PermissionsClient,
    private val userRepository: UserRepository
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: GetUsersPageApiRequest): PageResponseApiModel<UsersPageApiModel> {
        logger.info("GetUsersUsecase executing for request: $request")
        val allowedFields = getAllowedSortableContentPageFields()
        val pageable = request.getPageRequest(allowedFields, "userUUID")

        val usersPage = userRepository.findUsersPage(
            search = request.search,
            clientUUID = request.clientUUID,
            groupName = request.groupName,
            pageable = pageable
        )
        permissionsClient.assertPermissions(
            entity = "USER",
            action = "LIST",
            abacPermissionObject = ABACPermissionObjectMsg.newBuilder().build()
        )
        val items = usersPage.content.map { it.toApiModel() }
        return usersPage.getPageResponseApiModel(items)
    }

    fun getAllowedSortableContentPageFields() : Set<String> {
        return setOf(
            "userName",
            "userPhone",
            "userEmail",
            "groupName",
            "fullName",
            "userBlocked",
            "commentOnChange",
            "clientName",
            "createdBy",
            "updatedBy",
            "created",
            "updated",
        )
    }

}
