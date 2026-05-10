package ru.smart.executor.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.executor.domain.content.interfaces.ContentRepository

/**
 * ��������� ����� �������
 * @date 30.07.2022
 * @author Savoskin
 */
@Service
class GetFileUserUsecase(
    private val contentRepository: ContentRepository,
    private val fileGRPCClient: FileGRPCClient,
    private val translationService: TranslationService
) {

    private val LOG = LogManager.getLogger(this::class.java)

    val REDIRECT_LOCATION = "Location"

    fun execute(
        fileUUID: String
    ): ResponseEntity<String> {
        //try {
        //    validateAccessTokenUseCase.execute(accessToken)
        //} catch (ex: Exception) {
        //    LOG.error("Error authByToken: ${ex.localizedMessage}")
        //    return ResponseEntity.status(401).build()
        //}
        val downloadFile = try {
            fileGRPCClient.downloadClientFile(fileUUID)
        } catch (ex: Exception) {
            LOG.error("Error generate download presigned headers: ${ex.localizedMessage}")
            return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY).build()
            //val contentOptional = profileContentRepository.findByFileUUID(UUID.fromString(fileUUID))
            //if (contentOptional.isPresent) {
            //    val content = contentOptional.get()
            //    val userFile = fileRepository.findById(content.fileUUID).orElseThrow {
            //        SmartNotFoundException(translationService.translate("validation.file.not.found.by.uuid", fileUUID))
            //    }
            //    fileGRPCClient.uploadFile(
            //        fileUUID = userFile.fileUUID.toString(),
            //        userUUID = content.userUUID.toString(),
            //        fileMediaType = userFile.fileMediaType,
            //        userFileName = userFile.fileName,
            //        userFileContent = ByteString.copyFrom(userFile.fileImage)
            //    )
            //} else {
            //    LOG.error("********** ProfileContentOptional not found : $fileUUID")
            //}
            //fileGRPCClient.downloadFile(fileUUID)
        }

        val headers = HttpHeaders()
        try {
            headers.add(REDIRECT_LOCATION, downloadFile.filePath)
            headers.add("Content-Disposition", "attachment")
            headers.contentType = MediaType.valueOf(downloadFile.fileMediaType)
        } catch (ex: Exception) {
            LOG.error("Error generate download presigned headers: ${ex.localizedMessage}")
        }
        return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY).headers(headers).build()
    }


}
