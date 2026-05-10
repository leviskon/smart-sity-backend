package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.util.UUID
import javax.persistence.*
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_dashboards_playlists")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartDashboardPlaylist(

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "dashboard_playlist_uuid", unique = true)
    @NotNull
    val dashboardPlaylistUUID: UUID = UUID.randomUUID(),

    @Column(name = "dashboard_uuid")
    @NotNull
    val dashboardUUID: UUID,

    @Column(name = "playlist_uuid")
    @NotNull
    val playlistUUID: UUID,

    @Column(name = "dashboard_playlist_deleted")
    @NotNull
    var dashboardPlaylistDeleted: Boolean = false,

    @Column(name = "is_active")
    @NotNull
    var isActive: Boolean = false,

    @Column(name = "created_by")
    var createdBy: String? = null,

    @Column(name = "updated_by")
    var updateBy: String? = null

) : AbstractEntity()