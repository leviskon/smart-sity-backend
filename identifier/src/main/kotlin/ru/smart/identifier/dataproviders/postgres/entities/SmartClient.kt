package ru.smart.identifier.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.util.*
import javax.persistence.*
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_content_clients")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartClient(
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "content_client_uuid", unique = true)
    @NotNull
    val clientUUID: UUID = UUID.randomUUID(),

    @Column(name = "content_client_name", nullable = false)
    @NotNull
    var clientName: String,

    @Column(name = "content_client_description", nullable = true)
    var clientDescription: String?,

    @Column(name = "content_client_partner", nullable = false)
    @NotNull
    var isPartner: Boolean = false,

    @Column(name = "content_client_deleted")
    @NotNull
    var clientDeleted: Boolean = false,

    @Column(name = "created_by", nullable = true)
    var createdBy: String? = null,

    @Column(name = "updated_by", nullable = true)
    var updatedBy: String? = null

) : AbstractEntity()