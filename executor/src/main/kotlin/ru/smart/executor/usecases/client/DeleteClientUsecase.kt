package ru.smart.executor.usecases.client

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.ClientRepository
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*
import javax.transaction.Transactional

@Service
class DeleteClientUsecase(
    private val clientRepository: ClientRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(clientUUID: String) {
        logger.info("DeleteClientUsecase executing by clientUUID: $clientUUID")

        val user = getUserFromContextUsecase.execute()

        val client = clientRepository
            .findByClientUUIDAndClientDeletedFalse(UUID.fromString(clientUUID))
            .orElseThrow{ SmartNotFoundException(
                translationService.translate("validation.client.not.found.by.uuid", clientUUID)
            )}

        client.clientDeleted = true
        client.updatedBy = user.userName
        clientRepository.save(client)
    }

}