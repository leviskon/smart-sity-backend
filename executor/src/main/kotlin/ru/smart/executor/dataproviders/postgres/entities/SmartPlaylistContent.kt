package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.util.UUID
import javax.persistence.Entity
import javax.persistence.Table
import javax.persistence.Id
import javax.persistence.GeneratedValue
import javax.persistence.Column
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_playlists_contents")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartPlaylistContent(
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "playlist_content_uuid", unique = true)
    @NotNull
    val playlistContentUUID: UUID = UUID.randomUUID(),

    @Column(name = "playlist_uuid", nullable = false)
    @NotNull
    val playlistUUID: UUID,

    @Column(name = "client_uuid", nullable = false)
    @NotNull
    val clientUUID: UUID,

    @Column(name = "dashboard_content_uuid", nullable = false)
    @NotNull
    val contentUUID: UUID,

    @Column(name = "playlist_content_repeat", nullable = false)
    @NotNull
    var playlistContentRepeat: Int = 1,

    @Column(name = "playlist_content_deleted", nullable = false)
    @NotNull
    var playlistContentDeleted: Boolean = false,

    @Column(name = "created_by", nullable = true)
    var createdBy: String? = null,

    @Column(name = "updated_by", nullable = true)
    var updatedBy: String? = null
) : AbstractEntity()