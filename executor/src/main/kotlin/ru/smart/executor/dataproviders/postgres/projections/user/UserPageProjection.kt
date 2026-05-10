package ru.smart.executor.dataproviders.postgres.projections.user

import ru.smart.common.identity.UserGroupEnum
import java.sql.Timestamp
import java.util.*

interface UserPageProjection {

    val userUUID: UUID

    val userName: String

    val userAvatarUUID: UUID?

    var userPhone: String?

    var userEmail: String

    var groupName: UserGroupEnum

    var fullName: String?

    var userBlocked: Boolean

    var commentOnChange: String?

    var userPayload: String?

    val clientUUID: UUID?

    var clientName: String?

    val clientDescription: String?

    var createdBy: String?

    var updatedBy: String?

    var partner: Boolean?

    var created: Timestamp?

    var updated: Timestamp?
}