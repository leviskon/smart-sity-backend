package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.util.UUID
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.Id
import javax.persistence.Table
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_playlists")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartPlaylist(
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "playlist_uuid", nullable = false)
    @NotNull
    val playlistUUID: UUID = UUID.randomUUID(),

    @Column(name = "playlist_name", nullable = false)
    @NotNull
    var playlistName: String,

    @Column(name = "client_uuid", nullable = false)
    @NotNull
    var clientUUID: UUID? = null,

    @Column(name = "playlist_display_order", nullable = false)
    @NotNull
    var playlistDisplayOrder: Boolean,

    @Column(name = "playlist_content_sort", nullable = true)
    var playlistContentsSort: String? = null,

    @Column(name = "playlist_deleted", nullable = false)
    @NotNull
    var playlistDeleted: Boolean = false,

    @Column(name = "created_by", nullable = true)
    val createdBy: String? = null,

    @Column(name = "updated_by", nullable = true)
    var updatedBy: String? = null
) : AbstractEntity()