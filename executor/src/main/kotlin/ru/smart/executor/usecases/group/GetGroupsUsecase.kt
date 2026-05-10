package ru.smart.executor.usecases.group

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.repository.GroupRepository
import ru.smart.executor.entities.response.group.GroupApiModel

@Service
class GetGroupsUsecase(
    private val groupRepository: GroupRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(searchByGroupName: String?) : List<GroupApiModel> {
        logger.info("GetContentGroupsUsecase executing by searchByGroupName: $searchByGroupName")
        return groupRepository.findAllByContentGroupName(searchByGroupName?.lowercase())
    }

}