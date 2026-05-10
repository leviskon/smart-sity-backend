package ru.smart.executor.usecases.content

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.SmartForbiddenException
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.BaseMessage
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.domain.content.entities.SmartContent
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.entities.request.content.CreateContentApiRequest
import ru.smart.executor.entities.response.content.ContentWithPlaylistsApiModel
import ru.smart.executor.usecases.group.CheckGroupExistsOrThrowUsecase
import ru.smart.executor.usecases.client.CheckClientExistsOrThrowUsecase
import ru.smart.executor.usecases.file.UploadClientFilesUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toContentWithPlaylistsApiModel
import ru.smart.common.api.utils.toLocalDate
import ru.smart.common.api.utils.toStartTimestamp
import ru.smart.executor.util.file.getContentTypeEnum
import ru.smart.executor.util.file.getFileTypeEnum
import ru.smart.executor.validators.date.DatesValidator
import java.util.*

@Service
class CreateContentUsecase(
    private val contentRepository: ContentRepository,
    private val uploadClientFilesUsecase: UploadClientFilesUsecase,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkClientExistsOrThrowUsecase: CheckClientExistsOrThrowUsecase,
    private val checkGroupExistsOrThrowUsecase: CheckGroupExistsOrThrowUsecase,
    private val createPlaylistContentsByPlaylistUUIDsUsecase: AddContentPlaylistsUsecase,
    private val datesValidator: DatesValidator,
    private val translationService: TranslationService
) {

    private val logger = LogManager.getLogger(this.javaClass)

    @Transactional
    fun execute(
        request: CreateContentApiRequest,
        uploadFile: MultipartFile,
        coverFile: MultipartFile
    ) : ContentWithPlaylistsApiModel  {
        logger.info("CreateContentUsecase executing for request: $request")

        val user = getUserFromContextUsecase.execute()
        checkGroupExistsOrThrowUsecase.execute(request.groupUUID)

        val startDate = request.contentStartDateTime?.toLocalDate()
        val endDate = request.contentEndDateTime?.toLocalDate()

        datesValidator.validateEndDateMoreWhenStartDate(
            startDate,
            endDate,
            "contentEndDateTime")

        val clientUUID = if (user.groupName == UserGroupEnum.ADMIN) {
            val validateMessageList = ArrayList<BaseMessage>()
            if (request.clientUUID == null) {
                validateMessageList.add(
                    FieldValidationMessage(
                        ApiErrorType.VALIDATION,
                        translationService.translate("validation.passwordconfirm.not.equal"),
                        "clientUUID"
                    )
                )
            }

            if (validateMessageList.isEmpty()) {
                throw ValidationFieldException(
                    translationService.translate("validation.user.change.password"),
                    validateMessageList
                )
            }
            checkClientExistsOrThrowUsecase.execute(request.clientUUID!!)
            request.clientUUID
        } else {
            if (user.clientUUID == null) {
                throw SmartForbiddenException(translationService.translate(""))
            }

            user.clientUUID!!
        }

        val filesResponse = uploadClientFilesUsecase.execute(
            clientUUID = clientUUID,
            contentFile = uploadFile,
            coverFile = coverFile
        )

        val content = SmartContent(
            contentName = request.contentName.trim(),
            fileUUID = UUID.fromString(filesResponse.contentUuid),
            coverUUID = UUID.fromString(filesResponse.coverUuid),
            fileType = uploadFile.getFileTypeEnum(),
            viewFullscreen = request.viewFullscreen,
            groupUUID = request.groupUUID,
            clientUUID = clientUUID,
            contentType = uploadFile.getContentTypeEnum(),
            contentCategory = request.contentCategory,
            contentStartDateTime = startDate?.toStartTimestamp(),
            contentEndDateTime = endDate?.toStartTimestamp(),
            contentDuration = request.contentDuration,
            contentWidth = request.contentWidth,
            contentHeight = request.contentHeight,
            contentSize = uploadFile.size,
            createdBy = user.userName,
            updatedBy = user.userName,
        )

        val contentCreated = contentRepository.save(content)
        val playlistApiModels = createPlaylistContentsByPlaylistUUIDsUsecase.execute(
            request.playlistUUIDs,
            contentCreated.contentUUID,
            clientUUID,
            user.userName
        )

        return contentCreated.toContentWithPlaylistsApiModel(playlistApiModels)
    }
}