package ru.smart.executor.usecases.client

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartClient
import ru.smart.executor.dataproviders.postgres.repository.ClientRepository
import ru.smart.executor.entities.request.client.UpdateClientApiRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import javax.transaction.Transactional

@Service
class UpdateClientUsecase(
    private val clientRepository: ClientRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: UpdateClientApiRequest) : SmartClient {
        logger.info("UpdateClientUsecase executing for request: $request")

        val user = getUserFromContextUsecase.execute()

        clientRepository
            .existsByClientNameIgnoreCaseAndClientUUIDNotAndClientDeletedFalse(
                clientName = request.clientName,
                clientUUID = request.clientUUID
            ).takeIf { it }
            ?.also { throw SmartValidationException(
                translationService.translate("validation.update.client"),
                listOf(
                    ExceptionFieldValidationDetail(
                        "clientName",
                        translationService.translate("validation.client.by.name.exist", request.clientName))
                )
            )}

        val client = clientRepository
            .findByClientUUIDAndClientDeletedFalse(request.clientUUID)
            .orElseThrow{ SmartNotFoundException(
                translationService.translate("validation.client.not.found.by.uuid", request.clientUUID)
            )}

        client.clientName = request.clientName
        client.clientDescription = request.clientDescription
        client.isPartner = request.isPartner
        client.updatedBy = user.userName
        clientRepository.save(client)
        return client
    }

}