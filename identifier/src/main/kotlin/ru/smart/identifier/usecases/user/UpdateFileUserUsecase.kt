package ru.smart.identifier.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.entities.DashboardContentTypeEnum
import java.util.*

/**
 * @date 22.02.2023
 * @author Savoskin
 */
// TODO: Этот код был закомментирован, так как ломал сборку из-за того что было убрано свойство userUUID
//  в SmartDashboardContent
@Service
class UpdateFileUserUsecase(
//    private val fileGRPCClient: FileGRPCClient,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
//    private val dashboardContentRepository: DashboardContentRepository,
//    private val userProfileRepository: UserProfileRepository
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(
        contentType: String,
        profileContentType: DashboardContentTypeEnum,
        profileContentDescription: String,
        profileUUID: String?,
        fileName: String,
        fileImage: ByteArray
    ) { //DashboardContentApiResponse {

        LOG.info("Execute UpdateFileUserUsecase. request: $fileName")

//        val newFileUUID = UUIDUtil.uuid
//        val newProfileContentUUID = UUIDUtil.uuid
//
//        val user = getUserFromContextUsecase.execute()

        //val selectedProfileUUID = if (profileUUID == null) {
        //    userProfileRepository.findByUserUUIDAndProfileTypeAndProfileDeletedFalse(user.userUUID, ProfileTypeEnum.PERSON).first().profileUUID
        //} else {
        //    UUID.fromString(profileUUID)
        //}
//
        //val profileContent = updateProfileContent(
        //    profileContentList = dashboardContentRepository.findByUserUUIDAndProfileUUID(user.userUUID, selectedProfileUUID),
        //    userUUID = user.userUUID,
        //    profileUUID = selectedProfileUUID,
        //    fileUUID = newFileUUID,
        //    profileContentUUID = newProfileContentUUID,
        //    profileContentType = profileContentType,
        //    profileContentDescription = profileContentDescription
        //)

        Thread {
            try {
//                fileGRPCClient.uploadFile(
//                    fileUUID = newFileUUID.toString(),
//                    userUUID = user.userUUID.toString(),
//                    fileMediaType = getMediaType(fileName).toString(),
//                    userFileName = fileName,
//                    userFileContent = ByteString.copyFrom(fileImage)
//                )
                //dashboardContentRepository.save(profileContent)
            } catch (ex: Exception) {
                LOG.error("Error fileGRPCClient.uploadFile: ${ex.localizedMessage}")
            }
        }.start()

       // return dashboardContent.toApiModel()
    }


}
