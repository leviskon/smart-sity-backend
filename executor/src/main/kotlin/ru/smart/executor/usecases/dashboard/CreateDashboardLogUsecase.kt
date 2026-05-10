package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.domain.dataproviders.postgres.entities.Messages
import ru.smart.common.entities.DashboardLogEventTypeEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartDashboardLog
import ru.smart.executor.dataproviders.postgres.repository.DashboardLogRepository
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.dashboard.CreateDashboardLogApiRequest
import ru.smart.common.api.utils.toLocalDate
import java.time.LocalDate
import java.util.*
import javax.transaction.Transactional

@Service
class CreateDashboardLogUsecase(
    private val dashboardRepository: DashboardRepository,
    private val dashboardLogRepository: DashboardLogRepository,
    private val contentRepository: ContentRepository,
    private val translationService: TranslationService
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(dashboardUUID: UUID, request: CreateDashboardLogApiRequest) {
        logger.info("CreateDashboardLogUsecase executing by dashboardUUID: $dashboardUUID for request: $request")

        dashboardRepository
            .findByDashboardUUIDAndDashboardDeletedFalse(dashboardUUID)
            .orElseThrow{
                SmartNotFoundException(translationService.translate(Messages.Dashboard.NOT_FOUND))
            }

        var contentUUID: UUID? = null
        var logContentShowDate: LocalDate? = null

        request.logEventType
            .takeIf { it == DashboardLogEventTypeEnum.VIDEO_START }
            ?.let {
                if (request.contentUUID == null && request.fileUUID == null)
                    throw SmartBadRequestException(
                        translationService.translate(Messages.DashboardLog.TYPE_VIDEO_INVALID))

                if (request.logContentShowDate == null)
                    throw SmartBadRequestException(
                        translationService.translate(Messages.DashboardLog.SHOW_DATE_NOT_SET))

                if (request.fileUUID != null) {
                    val content = contentRepository
                        .findByFileUUIDAndContentDeletedFalse(UUID.fromString(request.fileUUID))
                        .orElseThrow {
                            SmartNotFoundException(translationService.translate(Messages.Content.NOT_FOUND))
                        }
                    contentUUID = content.contentUUID
                } else {
                    contentUUID = UUID.fromString(request.contentUUID)
                }

                logContentShowDate = request.logContentShowDate.toLocalDate(ApiModelConstants.DATE_ISO_FORMAT)
                contentRepository
                    .findByContentUUIDAndContentDeletedFalse(contentUUID!!)
                    .orElseThrow {
                        SmartNotFoundException(translationService.translate(Messages.Content.NOT_FOUND))
                    }
            }

        SmartDashboardLog(
            dashboardUUID = dashboardUUID,
            contentUUID = contentUUID,
            logEventType = request.logEventType,
            logPayload = request.logPayload.trim(),
            logContentShowDate = logContentShowDate
        ).let { dashboardLog -> dashboardLogRepository.save(dashboardLog) }
    }
}