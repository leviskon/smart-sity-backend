package ru.smart.executor.usecases.widget

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.WidgetRepository
import ru.smart.executor.entities.request.widget.DeleteWidgetsApiRequest
import java.util.UUID

@Service
class DeleteWidgetsUsecase(
    private val widgetRepository: WidgetRepository,
    private val translationService: TranslationService
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: DeleteWidgetsApiRequest) {
        logger.info("DeleteWidgetsUsecase executing with request: $request")

        val widgetsToDelete = widgetRepository.findAllById(request.widgetUUIDs)

        if (request.widgetUUIDs.size > widgetsToDelete.count()) {
            throw SmartNotFoundException(
                translationService.translate("validation.widget.not.found.by.uuids",
                    (request.widgetUUIDs - widgetsToDelete.map { it.widgetUUID }.toSet()).joinToString(", ")
                )
            )
        }

        widgetRepository.deleteAll(widgetsToDelete)
    }

}