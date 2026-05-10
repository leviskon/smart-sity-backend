package ru.smart.identifier.util

import org.apache.commons.io.FilenameUtils
import org.springframework.http.MediaType
import ru.smart.identifier.dataproviders.postgres.entities.Company
import ru.smart.identifier.dataproviders.postgres.entities.CompanyHistory
import ru.smart.identifier.dataproviders.postgres.projections.user.UserPageProjection
import ru.smart.identifier.entities.response.user.UserApiModel
import ru.smart.identifier.entities.response.user.UsersPageApiModel
import ru.smart.identifier.grpc.gen.AuthUserResponse
import ru.smart.identifier.entities.response.user.MeApiModel
import ru.smart.identifier.dataproviders.postgres.entities.SmartClient
import ru.smart.identifier.dataproviders.postgres.entities.SmartUser
import ru.smart.identifier.entities.response.auth.AuthResponse
import ru.smart.identifier.entities.response.company.ClientApiModel
import ru.smart.identifier.entities.response.company.CompanyApiModel

@Deprecated("Not needed anymore")
fun getMediaType(fileName: String): MediaType {
    return try {
        val extension = FilenameUtils.getExtension(fileName)
        MediaType.parseMediaType("image/$extension")
    } catch (e: Exception) {
        MediaType.APPLICATION_OCTET_STREAM
    }
}

internal fun SmartUser.toApiModel() = UserApiModel(
        userUUID = userUUID.toString(),
        userAvatarUUID = userAvatarUUID,
        userName = userName,
        userPhone = userPhone,
        groupName = groupName,
        userEmail = userEmail,
        fullName = fullName,
        userBlocked = userBlocked,
        commentOnChange = commentOnChange,
        clientUUID = clientUUID,
    )

internal fun SmartUser.toMeApiModel() = MeApiModel(
    userUUID = userUUID,
    userAvatarUUID = userAvatarUUID,
    userName = userName,
    userPhone = userPhone,
    email = userEmail,
    fullName = fullName,
    groupName = groupName
)

internal fun UserPageProjection.toApiModel() = UsersPageApiModel(
    userUUID = userUUID.toString(),
    userAvatarUUID = userAvatarUUID,
    userName = userName,
    userPhone = userPhone,
    groupName = groupName,
    userEmail = userEmail,
    fullName = fullName,
    userBlocked = userBlocked,
    commentOnChange = commentOnChange,
    userPayload = userPayload,
    client = clientUUID?.let {
        ClientApiModel(
            clientUUID = it,
            clientName = clientName ?: "",
            clientDescription = clientDescription,
            isPartner = partner ?: false
        )
    }
)

internal fun AuthUserResponse.toApiModel() =
    AuthResponse(
        accessToken = accessToken,
        refreshToken = refreshToken,
        userUUID = userUUID,
        tokenType = tokenType,
        expiresSeconds = expiresSeconds
    )

internal fun SmartClient.toClientApiModel() = ClientApiModel(
    clientUUID = clientUUID,
    clientName = clientName,
    isPartner = isPartner,
    clientDescription = clientDescription
)

internal fun Company.toApiModel(companyHistory: CompanyHistory) =
    CompanyApiModel(
        companyUUID = companyUUID.toString(),
        companyCode = companyCode,
        companyName = companyHistory.companyName,
        companyNote = companyHistory.companyNote,
        companyAddress = companyHistory.companyAddress,
        companyStatus = companyHistory.companyStatus,
        companyLogoFileUUID = companyHistory.companyLogoFileUUID,
        companyLegalAddress = companyHistory.companyLegalAddress,
        companyKindOfActivity = companyHistory.companyKindOfActivity,
        companyTaxpayerNumber = companyHistory.companyTaxpayerNumber,
        companyFormOfOrganization = companyHistory.companyFormOfOrganization
    )