package ru.smart.executor.usecases.client

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartClient
import ru.smart.executor.dataproviders.postgres.repository.ClientRepository
import java.util.*

@Service
class GetClientUsecase(
    private val clientRepository: ClientRepository,
    private val translationService: TranslationService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(clientUUID: String) : SmartClient {
        logger.info("GetClientUsecase executing by v: $clientUUID")

        return clientRepository
            .findByClientUUIDAndClientDeletedFalse(UUID.fromString(clientUUID))
            .orElseThrow{SmartNotFoundException(
                translationService.translate("validation.client.not.found.by.uuid", clientUUID)
            )}
    }

}