package ru.smart.common.identity

import com.fasterxml.jackson.annotation.JsonIgnore
import ru.smart.common.grpc.gen.Identity

data class Initiator(
    val userUUID: String,
    val groupName: String
) {

    companion object {
        val SYSTEM =
            Initiator( "system_user_uuid", "SYSTEM")

        fun isSystemUserUUID(uuid: String): Boolean {
            return uuid.contains("_")
        }

        fun isNotSystemUserUUID(uuid: String): Boolean {
            return !isSystemUserUUID(uuid)
        }
    }

    fun toIdentity(): Identity {
        return Identity.newBuilder()
            .setUserUUID(userUUID)
            .setGroupName(groupName)
            .build()
    }

    @get:JsonIgnore
    val isSystem: Boolean
        get() = this.groupName == SYSTEM.groupName

    @get:JsonIgnore
    val isNotSystem: Boolean
        get() = this.groupName != SYSTEM.groupName

    @get:JsonIgnore
    val isAdmin: Boolean
        get() = this.groupName == UserGroupEnum.ADMIN.name

    @get:JsonIgnore
    val isNotAdmin: Boolean = !isAdmin
}

fun Identity.toInitiator(): Initiator {
    kotlin.require(!userUUID.isNullOrBlank()) { "user UUID should not be blank" }
    kotlin.require(!groupName.isNullOrBlank()) { "groupName should not be blank" }
    return Initiator(userUUID, groupName)
}


