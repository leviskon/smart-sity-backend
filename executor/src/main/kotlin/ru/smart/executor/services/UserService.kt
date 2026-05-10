package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.entities.request.user.*
import ru.smart.common.api.entities.EnumApiModel
import ru.smart.common.api.entities.ListApiModel
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.user.MeApiModel
import ru.smart.executor.entities.response.user.UserApiModel
import ru.smart.executor.entities.response.user.UserLogApiModel
import ru.smart.executor.entities.response.user.UsersPageApiModel
import ru.smart.executor.usecases.user.*
import ru.smart.executor.util.convert.toApiModel

@Service
class UserService(
    private val getUserUsecase: GetUserUsecase,
    private val getUsersUsecase: GetUsersUsecase,
    private val createUserUsecase: CreateUserUsecase,
    private val updateUserUsecase: UpdateUserUsecase,
    private val updateUserPasswordUsecase: UpdateUserPasswordUsecase,
    private val deleteUserUsecase: DeleteUserUsecase,
    private val createUserLogUsecase: CreateUserLogUsecase,
    private val getUserLogUsecase: GetUserLogUsecase,
    private val updateMeUsecase: UpdateMeUsecase,
    private val getMeUsecase: GetMeUsecase,
    private val uploadMeAvatarFileUsecase: UploadMeAvatarFileUsecase,
    private val resetMyEmailUsecase: ResetMyEmailUsecase,
    private val changeMyEmailUsecase: ChangeMyEmailUsecase,
    private val getUserRolesUsecase: GetUserRolesUsecase
) {

    private val LOG = LogManager.getLogger(this::class.java)

    fun getUser(userUUID: String): UserApiModel {
        return getUserUsecase.execute(userUUID)
    }

    fun getUsers(request: GetUsersPageApiRequest): PageResponseApiModel<UsersPageApiModel> {
        return getUsersUsecase.execute(request)
    }

    fun createUser(request: CreateUserApiRequest): UserApiModel {
        return createUserUsecase.execute(request, false).toApiModel()
    }

    fun updateUser(userUUID: String, request: UpdateUserApiRequest): UserApiModel {
        return updateUserUsecase.execute(userUUID, request)
    }

    fun updateUserPassword(userUUID: String, request: UpdateUserPasswordApiRequest): UserApiModel {
        return updateUserPasswordUsecase.execute(userUUID, request)
    }

    fun deleteUser(userUUID: String) {
        return deleteUserUsecase.execute(userUUID)
    }

    //fun updateFileUser(
    //    contentType: String,
    //    profileContentType: DashboardContentTypeEnum,
    //    profileContentDescription: String,
    //    profileUUID: String?,
    //    fileName: String,
    //    fileImage: ByteArray
    //): DashboardContentApiResponse {
    //
    //    return updateFileUserUsecase.execute(
    //        contentType = contentType,
    //        profileContentType = profileContentType,
    //        profileContentDescription = profileContentDescription,
    //        profileUUID = profileUUID,
    //        fileName = fileName,
    //        fileImage = fileImage
    //    )
    //}

    @Deprecated(message = "This method is deprecated. Use DeleteDashboardContentsUsecase.execute(dashboardContentUUIDs) instead.")
    fun deleteProfileContent(
        profileContentUUID: String
    ) {
//        deleteDashboardContentsUsecase.execute(profileContentUUID)
    }

    fun createUserLog(request: CreateUserLogApiRequest) {
        return createUserLogUsecase.execute(request)
    }

    fun getUserLogs(userUUID: String, request: GetUserLogsPageRequest): PageResponseApiModel<UserLogApiModel> {
        return getUserLogUsecase.execute(userUUID, request)
    }

    fun updateMe(request: UpdateMeApiRequest, avatarFile: MultipartFile?) : MeApiModel {
        LOG.info("UserService.updateMe executing UpdateMeUsecase for request: $request, fileName: ${avatarFile?.name}")
        return updateMeUsecase.execute(request, avatarFile)
    }

    fun getMe() : MeApiModel {
        LOG.info("UserService.getMe executing GetMeUsecase")
        return getMeUsecase.execute()
    }

    fun uploadMeAvatarFile(avatarFile: MultipartFile) : MeApiModel {
        LOG.info("UserService.uploadMeAvatarFile executing UploadMeImageUsecase with file name: ${avatarFile.originalFilename}")
        return uploadMeAvatarFileUsecase.execute(avatarFile)
    }

    fun resetMeEmail(request: ResetMyEmailRequest) {
        LOG.info("UserService.resetMeEmail executing ResetMeEmailUsecase for current user with request: $request")
        resetMyEmailUsecase.execute(request)
    }

    fun changeMyEmail(request: ChangeMyEmailRequest) : MeApiModel {
        LOG.info("UserService.changeMyEmail executing ChangeMyEmailUsecase for current user with request: $request")
        return changeMyEmailUsecase.execute(request)
    }

    fun getUserRoles() : ListApiModel<EnumApiModel<UserGroupEnum>> {
        LOG.info("UserService.getUserRoles executing GetUserRolesUsecase for request")
        return getUserRolesUsecase.execute()
    }
}