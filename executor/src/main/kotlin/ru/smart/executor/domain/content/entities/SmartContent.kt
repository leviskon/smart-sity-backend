package ru.smart.executor.domain.content.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import ru.smart.common.entities.ContentCategoryEnum
import javax.persistence.Entity
import javax.persistence.Table
import javax.persistence.Id
import javax.persistence.GeneratedValue
import javax.persistence.Column
import javax.persistence.Enumerated
import javax.persistence.EnumType
import ru.smart.common.entities.DashboardContentTypeEnum
import ru.smart.common.entities.FileTypeEnum
import ru.smart.common.grpc.gen.ABACPermissionObjectMsg
import ru.smart.common.grpc.gen.ContextObject
import ru.smart.common.permission.ABACPermissionObjectProducer
import java.sql.Timestamp
import java.util.*

import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_dashboard_content")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartContent(

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "dashboard_content_uuid", unique = true)
    @NotNull
    val contentUUID: UUID = UUID.randomUUID(),

    @Column(name = "dashboard_content_name")
    @NotNull
    var contentName: String,

    @Column(name = "file_uuid", unique = true)
    @NotNull
    var fileUUID: UUID,

    @Column(name = "cover_uuid", unique = true)
    @NotNull
    var coverUUID: UUID,

    @Column(name = "content_group_uuid")
    @NotNull
    var groupUUID: UUID,

    @Column(name = "content_client_uuid")
    @NotNull
    var clientUUID: UUID,

    @Column(name = "file_type")
    @Enumerated(EnumType.STRING)
    @NotNull
    var fileType: FileTypeEnum,

    @Column(name = "view_fullscreen")
    @NotNull
    var viewFullscreen: Boolean = false,

    @Column(name = "content_duration")
    @NotNull
    var contentDuration: Double,

    @Column(name = "content_width")
    @NotNull
    var contentWidth: Int,

    @Column(name = "content_height")
    @NotNull
    var contentHeight: Int,

    @Column(name = "content_size")
    @NotNull
    var contentSize: Long,

    @Column(name = "dashboard_content_category")
    @Enumerated(EnumType.STRING)
    @NotNull
    val contentCategory: ContentCategoryEnum,

    @Column(name = "dashboard_content_type")
    @Enumerated(EnumType.STRING)
    @NotNull
    val contentType: DashboardContentTypeEnum,

    @Column(name = "content_start_date_time", nullable = true)
    var contentStartDateTime: Timestamp? = null,

    @Column(name = "content_end_date_time", nullable = true)
    var contentEndDateTime: Timestamp? = null,

    @Column(name = "created_by", nullable = true)
    var createdBy: String? = null,

    @Column(name = "updated_by", nullable = true)
    var updatedBy: String? = null,

    @Column(name = "dashboard_content_deleted", nullable = false)
    @NotNull
    var contentDeleted: Boolean = false

) : AbstractEntity(), ABACPermissionObjectProducer {
    override fun toPermissionObject(): ABACPermissionObjectMsg {
        return ABACPermissionObjectMsg.newBuilder()
            .setName("Resource")
            .setFieldValues(
                ContextObject.newBuilder()
                    .putFields("clientUUID", clientUUID.toString())
                    .build()
            ).build()
    }
}

