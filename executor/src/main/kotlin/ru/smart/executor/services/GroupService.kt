package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.entities.request.group.CreateGroupApiRequest
import ru.smart.executor.entities.request.group.UpdateGroupApiRequest
import ru.smart.executor.entities.response.group.GroupApiModel
import ru.smart.executor.usecases.group.*
import ru.smart.executor.util.convert.toGroupApiModel

@Service
class GroupService(
    private val createGroupUsecase: CreateGroupUsecase,
    private val updateGroupUsecase: UpdateGroupUsecase,
    private val getGroupUsecase: GetGroupUsecase,
    private val getGroupsUsecase: GetGroupsUsecase,
    private val deleteGroupUsecase: DeleteGroupUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun createGroup(request: CreateGroupApiRequest) : GroupApiModel {
        logger.info("GroupService executing CreateGroupUsecase for request: $request")
        return createGroupUsecase.execute(request).toGroupApiModel()
    }

    fun updateGroup(request: UpdateGroupApiRequest) : GroupApiModel {
        logger.info("GroupService executing UpdateGroupUsecase for request: $request")
        return updateGroupUsecase.execute(request).toGroupApiModel()
    }

    fun getGroup(groupUUID: String) : GroupApiModel {
        logger.info("GroupService executing UpdateGroupUsecase by groupUUID: $groupUUID")
        return getGroupUsecase.execute(groupUUID).toGroupApiModel()
    }

    fun getGroups(searchByContentGroupName: String?) : List<GroupApiModel> {
        logger.info("GroupService executing GetGroupsUsecase")
        return getGroupsUsecase.execute(searchByContentGroupName)
    }

    fun deleteGroup(groupUUID: String) {
        logger.info("GroupService executing DeleteGroupUsecase by groupUUID: $groupUUID")
        deleteGroupUsecase.execute(groupUUID)
    }

}