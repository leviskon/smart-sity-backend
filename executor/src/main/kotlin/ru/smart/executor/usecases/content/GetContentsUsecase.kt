package ru.smart.executor.usecases.content

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.entities.response.content.ContentApiModel

@Service
class GetContentsUsecase(
    private val contentRepository: ContentRepository
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : List<ContentApiModel> {
        logger.info("GetContentsUsecase executing to get all active contents from db")
        return contentRepository.findAllByContentDeletedFalse().map {
            ContentApiModel(
                contentUUID=it.contentUUID,
                contentName = it.contentName,
                coverUUID = it.coverUUID,
                fileUUID = it.fileUUID,
                fileType = it.fileType,
                contentType = it.contentType,
                contentWidth = it.contentWidth,
                contentHeight = it.contentWidth,
                contentSize = it.contentSize,
                contentDuration = it.contentDuration,
            )
        }
    }

}