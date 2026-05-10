package ru.smart.executor.usecases.client

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.ClientRepository
import java.util.*
import kotlin.jvm.Throws

@Service
class CheckClientExistsOrThrowUsecase(
    private val clientRepository: ClientRepository,
    private val translationService: TranslationService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Throws(SmartValidationException::class)
    fun execute(clientUUID: UUID) {
        logger.info("CheckClientExistsOrThrowUsecase executing by clientUUID: $clientUUID")

        clientRepository
            .existsByClientUUIDAndClientDeletedFalse(clientUUID)
            .takeIf { !it }
            ?.also { throw SmartValidationException(
                translationService.translate(
                    "validation.client.not.found.by.uuid", clientUUID),
                listOf(
                    ExceptionFieldValidationDetail(
                        "clientUUID",
                        translationService.translate("validation.client.not.found"))
                )
            )}
    }
}