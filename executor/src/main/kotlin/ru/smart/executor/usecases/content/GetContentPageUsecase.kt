package ru.smart.executor.usecases.content

import org.apache.logging.log4j.LogManager
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.common.UUIDUtil.toUUIDOrNull
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.domain.content.projections.DashboardContentPageProjection
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.entities.request.content.ContentPageApiRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.content.ContentPageApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toContentPageApiModel
import ru.smart.common.api.utils.toEndTimestamp
import ru.smart.common.api.utils.toLocalDate
import ru.smart.common.api.utils.toStartTimestamp
import ru.smart.executor.util.page.getPageRequest
import ru.smart.executor.util.page.getPageResponseApiModel
import ru.smart.executor.validators.date.DatesValidator
import java.time.LocalDate
import java.util.UUID
import javax.transaction.Transactional

@Service
class GetContentPageUsecase(
    private val contentRepository: ContentRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val datesValidator: DatesValidator,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(
        request: ContentPageApiRequest
    ) : PageResponseApiModel<ContentPageApiModel> {
        logger.info("GetContentPageUsecase executing for request: $request")
        val allowedFields = getAllowedSortableContentPageFields()
        val pageable = request.getPageRequest(allowedFields, "contentUUID")
        val user = getUserFromContextUsecase.execute()

        val contentPage = when (user.groupName) {
            UserGroupEnum.ADMIN -> {
                logger.info("Returning content page for ADMIN with UUID: ${user.userUUID}")
                getAdminContentPage(request, pageable)
            }
            UserGroupEnum.CLIENT -> {
                logger.info("Returning content page for USER with userUUID: ${user.userUUID} clientUUID: ${user.clientUUID}")
                getUserContentPage(request, user.clientUUID, pageable)
            }
            else -> {
                logger.info("Returning empty content page for unknown user group: ${user.groupName}")
                PageImpl(emptyList(), pageable, 0)
            }
        }

        val items = contentPage.content.map { it.toContentPageApiModel() }
        return contentPage.getPageResponseApiModel(items)
    }

    private fun getAdminContentPage(
        request: ContentPageApiRequest,
        pageable: PageRequest) : Page<DashboardContentPageProjection> {
        val dates = getLocalDates(request)

        return contentRepository.findContentPage(
            search = request.search?.lowercase(),
            clientUUID = request.clientUUID?.toUUIDOrNull(),
            playlistUUID = request.playlistUUID?.toUUIDOrNull(),
            selectedGroups = request.selectedGroups?.map { it.toUUID() }?.toSet(),
            selectedCategories = request.selectedCategories,
            startDate = dates.component1()?.toStartTimestamp(),
            endDate = dates.component2()?.toEndTimestamp(),
            pageable = pageable
        )
    }

    private fun getUserContentPage(
        request: ContentPageApiRequest,
        clientUUID: UUID?,
        pageable: PageRequest,
    ) : Page<DashboardContentPageProjection> {

        return if (clientUUID != null) {
            val dates = getLocalDates(request)

            contentRepository.findContentPage(
                search = request.search?.lowercase(),
                clientUUID = clientUUID,
                playlistUUID = request.playlistUUID?.toUUIDOrNull(),
                selectedGroups = request.selectedGroups?.map { it.toUUID() }?.toSet(),
                selectedCategories = request.selectedCategories,
                startDate = dates.component1()?.toStartTimestamp(),
                endDate = dates.component2()?.toEndTimestamp(),
                pageable = pageable
            )
        } else {
            PageImpl(emptyList(), pageable, 0)
        }
    }

    private fun getLocalDates(request: ContentPageApiRequest) : Pair<LocalDate?, LocalDate?> {
        val startDate = request.startDate?.toLocalDate()
        val endDate = request.endDate?.toLocalDate()

        datesValidator.validateEndDateMoreWhenStartDate(
            startDateTime = startDate,
            endDateTime = endDate,
            "endDate"
        )

        return startDate to endDate
    }

    private fun getAllowedSortableContentPageFields() : Set<String> {
        return setOf(
            "contentUUID",
            "coverUUID",
            "contentName",
            "contentCategory",
            "contentDuration",
            "groupName",
            "clientName",
            "contentStartDateTime",
            "contentEndDateTime",
            "created",
            "updated",
        )
    }
}
