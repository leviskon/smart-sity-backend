package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.databind.JsonNode
import org.hibernate.annotations.Type
import org.springframework.data.domain.Persistable
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.util.UUID
import java.util.UUID.randomUUID
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id
import javax.persistence.Table
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_screen_drafts")
data class SmartSolutionScreen(
    @Id
    @Column(name = "screen_draft_uuid", unique = true)
    @NotNull
    var screenUUID: UUID = randomUUID(),

    @Column(name = "solution_draft_uuid", nullable = false)
    var solutionUUID: UUID,

    @Column(name = "playlist_uuid", nullable = true)
    var playlistUUID: UUID? = null,

    @Column(name = "screen_draft_name", nullable = false)
    var screenName: String,

    @Column(name = "screen_draft_x", nullable = false)
    var screenX: Int,

    @Column(name = "screen_draft_y", nullable = false)
    var screenY: Int,

    @Column(name = "screen_draft_width", nullable = false)
    var screenWidth: Int,

    @Column(name = "screen_draft_height", nullable = false)
    var screenHeight: Int,

    @Type(type = "jsonb")
    @Column(name = "screen_draft_payload", columnDefinition = "jsonb", nullable = true)
    var screenPayload: JsonNode? = null,

    @Column(name = "screen_draft_deleted", nullable = false)
    var screenDeleted: Boolean = false,

    @Column(name = "created_by", updatable = false)
    val createdBy: String,

    @Column(name = "updated_by")
    var updatedBy: String,

) : AbstractEntity(), Persistable<UUID> {
    @Transient
    private var _isNew: Boolean = false
    override fun getId(): UUID = screenUUID
    override fun isNew(): Boolean = _isNew
    fun markNew(): SmartSolutionScreen = apply { _isNew = true }
}