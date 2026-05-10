package ru.smart.executor.usecases.client

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartClient
import ru.smart.executor.dataproviders.postgres.repository.ClientRepository
import ru.smart.executor.entities.request.client.CreateClientApiRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import javax.transaction.Transactional

@Service
class CreateClientUsecase(
    private val clientRepository: ClientRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: CreateClientApiRequest) : SmartClient {
        logger.info("CreateClientUsecase executing for request $request")
        val user = getUserFromContextUsecase.execute()

        clientRepository
            .existsByClientNameIgnoreCaseAndClientDeletedFalse(request.clientName)
            .takeIf { it }
            ?.also { throw SmartValidationException(
                translationService.translate("validation.create.client"),
                listOf(ExceptionFieldValidationDetail(
                    "clientName",
                    translationService.translate("validation.client.by.name.exist", request.clientName))
                )
            )}

        val contentClient = SmartClient(
            clientName = request.clientName,
            clientDescription = request.clientDescription,
            isPartner = request.isPartner,
            createdBy = user.userName,
            updatedBy = user.userName
        )

        return clientRepository.save(contentClient)
    }
}