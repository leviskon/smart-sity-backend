package ru.smart.identifier.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.grpc.gen.ABACPermissionObjectMsg
import ru.smart.common.grpc.gen.ContextObject
import ru.smart.common.permission.ABACPermissionObjectProducer
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import ru.smart.common.identity.UserGroupEnum
import java.util.*
import javax.persistence.*

import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_users")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartUser(

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "user_uuid", unique = true)
    @NotNull
    val userUUID: UUID = UUID.randomUUID(),

    @Column(name = "user_avatar_uuid")
    var userAvatarUUID: UUID? = null,

    @Column(name = "user_name")
    val userName: String,

    @Column(name = "user_phone")
    var userPhone: String?,

    @Column(name = "user_email")
    var userEmail: String,

    @Column(name = "password")
    var password: String,

    @Column(name = "group_name")
    @Enumerated(EnumType.STRING)
    var groupName: UserGroupEnum,

    @Column(name = "full_name")
    var fullName: String?,

    @Column(name = "user_blocked")
    var userBlocked: Boolean = false,

    @Column(name = "comment_on_change")
    var commentOnChange: String? = null,

    @Column(name = "user_payload")
    var userPayload: String? = null,

    @Column(name = "user_deleted")
    var userDeleted: Boolean = false,

    @Column(name = "client_uuid", nullable = true)
    var clientUUID: UUID? = null,

    @Column
    var createdBy: String? = null,

    @Column
    var updatedBy: String? = null

): AbstractEntity(), ABACPermissionObjectProducer {

    override fun toPermissionObject(): ABACPermissionObjectMsg {
        return ABACPermissionObjectMsg.newBuilder()
            .setName("User")
            .setFieldValues(
                ContextObject.newBuilder()
                    .putFields("userUUID", userUUID.toString())
                    .putFields("userName", userName)
                    .putFields("userEmail", userEmail)
                    .putFields("fullName", fullName)
                    .putFields("clientUUID", clientUUID?.toString() ?: "")
                    .build()
            ).build()
    }

}

