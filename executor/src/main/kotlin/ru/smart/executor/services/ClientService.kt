package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.entities.request.client.CreateClientApiRequest
import ru.smart.executor.entities.request.client.UpdateClientApiRequest
import ru.smart.executor.entities.response.client.ClientApiModel
import ru.smart.executor.usecases.client.CreateClientUsecase
import ru.smart.executor.usecases.client.GetClientUsecase
import ru.smart.executor.usecases.client.GetClientsUsecase
import ru.smart.executor.usecases.client.UpdateClientUsecase
import ru.smart.executor.usecases.client.DeleteClientUsecase
import ru.smart.executor.util.convert.toClientApiModel

@Service
class ClientService(
    private val createClientUsecase: CreateClientUsecase,
    private val updateClientUsecase: UpdateClientUsecase,
    private val getClientUsecase: GetClientUsecase,
    private val getClientsUsecase: GetClientsUsecase,
    private val deleteClientUsecase: DeleteClientUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun createContentClient(request: CreateClientApiRequest) : ClientApiModel {
        logger.info("ClientService execute CreateClientUsecase for request: $request")
        return createClientUsecase.execute(request).toClientApiModel()
    }

    fun updateClient(request: UpdateClientApiRequest) : ClientApiModel {
        logger.info("ClientService execute UpdateClientUsecase for request: $request")
        return updateClientUsecase.execute(request).toClientApiModel()
    }

    fun deleteClient(clientUUID: String) {
        logger.info("ClientService execute DeleteClientUsecase by clientUUID: $clientUUID")
        return deleteClientUsecase.execute(clientUUID)
    }

    fun getClient(clientUUID: String) : ClientApiModel {
        logger.info("ClientService execute GetClientUsecase by clientUUID: $clientUUID")
        return getClientUsecase.execute(clientUUID).toClientApiModel()
    }

    fun getClients(searchByClientName: String?) : List<ClientApiModel> {
        logger.info("ClientService execute GetClientsUsecase by searchByClientName: $searchByClientName")
        return getClientsUsecase.execute(searchByClientName)
    }

}