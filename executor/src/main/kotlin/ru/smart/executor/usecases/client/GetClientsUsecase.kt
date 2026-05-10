package ru.smart.executor.usecases.client

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.repository.ClientRepository
import ru.smart.executor.entities.response.client.ClientApiModel

@Service
class GetClientsUsecase(
    private val clientRepository: ClientRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(searchByClientName: String?) : List<ClientApiModel> {
        logger.info("GetClientsUsecase executing by searchByClientName: $searchByClientName")
        return clientRepository.findAllByContentClientName(searchByClientName?.lowercase())
    }
}