package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.databind.JsonNode
import org.hibernate.annotations.Type
import org.springframework.data.domain.Persistable
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import ru.smart.common.entities.DashboardWidgetType
import java.util.UUID
import java.util.UUID.randomUUID
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.EnumType
import javax.persistence.Enumerated
import javax.persistence.Id
import javax.persistence.Table
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_screen_widgets")
data class SmartPublishedScreenWidget(
    @Id
    @Column(name = "screen_widget_uuid", unique = true)
    @NotNull
    val screenWidgetUUID: UUID = randomUUID(),

    @Column(name = "screen_uuid", nullable = false)
    val screenUUID: UUID,

    @Column(name = "widget_code", nullable = false)
    @Enumerated(EnumType.STRING)
    var widgetCode: DashboardWidgetType,

    @Type(type = "jsonb")
    @Column(name = "widget_payload", columnDefinition = "jsonb", nullable = true)
    var widgetPayload: JsonNode? = null,

    @Column(name = "created_by", updatable = false)
    val createdBy: String,

    @Column(name = "updated_by")
    var updatedBy: String,
): AbstractEntity(), Persistable<UUID> {
    @Transient
    private var _isNew: Boolean = false
    override fun getId(): UUID = screenWidgetUUID
    override fun isNew(): Boolean = _isNew
    fun markNew(): SmartPublishedScreenWidget = apply { _isNew = true }
}