package ru.smart.executor.usecases.content

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.domain.content.entities.SmartContent
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.entities.request.content.UpdateContentApiRequest
import ru.smart.executor.usecases.access.CheckContentAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.common.api.utils.toLocalDate
import ru.smart.common.api.utils.toStartTimestamp
import ru.smart.executor.validators.date.DatesValidator
import javax.transaction.Transactional

@Service
class UpdateContentUsecase(
    private val contentRepository: ContentRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val datesValidator: DatesValidator,
    private val checkContentAccessUsecase: CheckContentAccessUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: UpdateContentApiRequest) : SmartContent {
        logger.info("UpdateContentUsecase executing for request: $request")

        val startDate = request.contentStartDateTime?.toLocalDate()
        val endDate = request.contentEndDateTime?.toLocalDate()

        datesValidator.validateEndDateMoreWhenStartDate(
            startDate,
            endDate,
            "contentEndDateTime"
        )

        val content = contentRepository
            .findByContentUUIDAndContentDeletedFalse(request.contentUUID)
            .orElseThrow{
                SmartValidationException(
                    translationService.translate(
                        "validation.content.not.found.by.uuid", request.contentUUID
                    ),
                    listOf(
                        ExceptionFieldValidationDetail(
                            "dashboardContentUUID",
                            translationService.translate("validation.content.not.found")
                        )
                    )
                )
            }

        val user = getUserFromContextUsecase.execute()
        checkContentAccessUsecase.execute(user, content.clientUUID)
        content.contentName = request.contentName
        content.contentStartDateTime = startDate?.toStartTimestamp()
        content.contentEndDateTime = endDate?.toStartTimestamp()
        content.updatedBy = user.userName
        val updatedDashboardContent = contentRepository.save(content)
        return updatedDashboardContent
    }

}