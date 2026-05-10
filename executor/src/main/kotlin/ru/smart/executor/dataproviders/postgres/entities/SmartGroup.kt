package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.util.*
import javax.persistence.*
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_content_groups")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartGroup(
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "content_group_uuid", unique = true)
    @NotNull
    val groupUUID: UUID = UUID.randomUUID(),

    @Column(name = "content_group_name", nullable = false)
    @NotNull
    var groupName: String,

    @Column(name = "content_group_description", nullable = true)
    var groupDescription: String?,

    @Column(name = "content_group_deleted")
    @NotNull
    var groupDeleted: Boolean = false,

    @Column(name = "created_by", nullable = true)
    var createdBy: String? = null,

    @Column(name = "updated_by", nullable = true)
    var updatedBy: String? = null

) : AbstractEntity()