package ru.smart.executor.usecases.content

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import reactor.core.publisher.Mono
import reactor.core.scheduler.Schedulers
import ru.smart.common.SmartForbiddenException
import ru.smart.common.SmartInternalErrorException
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.BaseMessage
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.common.entities.FileProcessMessageEnum
import ru.smart.common.identity.UserGroupEnum
import ru.smart.common.rpc.toCauseInfo
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.executor.domain.content.entities.SmartContent
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.entities.request.content.CreateContentApiRequest
import ru.smart.common.api.entities.file.FilesUploadStreamGrpcApiRequest
import ru.smart.common.api.entities.file.FileUploadProgressApiModel
import ru.smart.executor.usecases.client.CheckClientExistsOrThrowUsecase
import ru.smart.executor.usecases.file.UploadClientFilesUsecase
import ru.smart.executor.usecases.group.CheckGroupExistsOrThrowUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toFileGrpcRequest
import ru.smart.common.api.utils.toLocalDate
import ru.smart.common.api.utils.toStartTimestamp
import ru.smart.executor.util.file.getContentTypeEnum
import ru.smart.executor.util.file.getFileTypeEnum
import ru.smart.executor.validators.date.DatesValidator
import ru.smart.common.grpc.gen.FileUploadStatus
import java.lang.Long.sum
import java.util.*

@Service
class CreateContentViaStreamUsecase(
    private val contentRepository: ContentRepository,
    private val uploadClientFilesUsecase: UploadClientFilesUsecase,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkClientExistsOrThrowUsecase: CheckClientExistsOrThrowUsecase,
    private val checkGroupExistsOrThrowUsecase: CheckGroupExistsOrThrowUsecase,
    private val translationService: TranslationService,
    private val fileGRPCClient: FileGRPCClient,
    private val datesValidator: DatesValidator,
) {

    private val logger = LogManager.getLogger(this.javaClass)

    fun execute(
        request: CreateContentApiRequest,
        coverFile: MultipartFile,
        uploadFile: MultipartFile
    ): FileUploadProgressApiModel {
        val processUUID = UUID.randomUUID().toString()
        logger.info("CreateContentUsecase executing async with processUUID: $processUUID for request: $request")

        val startDate = request.contentStartDateTime?.toLocalDate()
        val endDate = request.contentEndDateTime?.toLocalDate()

        datesValidator.validateEndDateMoreWhenStartDate(
            startDate,
            endDate,
            "contentEndDateTime")

        val user = getUserFromContextUsecase.execute()
        checkGroupExistsOrThrowUsecase.execute(request.groupUUID)

        val clientUUID = if (user.groupName == UserGroupEnum.ADMIN) {
            val validateMessageList = ArrayList<BaseMessage>()
            if (request.clientUUID == null) {
                validateMessageList.add(
                    FieldValidationMessage(
                        ApiErrorType.VALIDATION,
                        translationService.translate("validation.required.field"),
                        "clientUUID"
                    )
                )
            }

            if (validateMessageList.isNotEmpty()) {
                throw ValidationFieldException(
                    translationService.translate("validation.custom.error"),
                    validateMessageList
                )
            }
            checkClientExistsOrThrowUsecase.execute(request.clientUUID!!)
            request.clientUUID
        } else {
            if (user.clientUUID == null) {
                throw SmartForbiddenException(translationService.translate("permission.denied"))
            }

            user.clientUUID!!
        }

        val cover = coverFile.toFileGrpcRequest()
        val video = uploadFile.toFileGrpcRequest()

        val uploadRequest = FilesUploadStreamGrpcApiRequest(
            clientUUID = clientUUID.toString(),
            userUUID = user.userUUID.toString(),
            totalBytes = sum(coverFile.size, uploadFile.size),
            processUUID = processUUID,
            files = listOf(cover, video)
        )

        fileGRPCClient.startUploadProcess(uploadRequest)

        Mono.fromFuture {
            uploadClientFilesUsecase.executeAsync(
                uploadRequest,
                coverFile,
                uploadFile
            ).thenApply {
                if (it.status == FileUploadStatus.COMPLETED) {
                    val content = SmartContent(
                        contentName = request.contentName.trim(),
                        fileUUID = UUID.fromString(video.fileUUID),
                        coverUUID = UUID.fromString(cover.fileUUID),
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
                        contentSize = video.fileTotalBytes,
                        createdBy = user.userName,
                        updatedBy = user.userName,
                    )

                    contentRepository.save(content)
                    logger.info("CreateContentUsecase created content in DB with contentUUID: ${content.contentUUID} after save files")
                }
            }
        }.onErrorResume { ex ->
            logger.error("Error during CreateContentUsecase async file upload: ${ex.message}", ex)
            throw SmartInternalErrorException(ex.localizedMessage, ex.toCauseInfo())
        }.subscribeOn(Schedulers.boundedElastic()).subscribe()

        return FileUploadProgressApiModel(
            processUUID = processUUID,
            status = FileUploadStatus.PROCESSING,
            progress = 0,
            message = translationService.translate(FileProcessMessageEnum.PROCESSING.messageKey)
        )
    }
}