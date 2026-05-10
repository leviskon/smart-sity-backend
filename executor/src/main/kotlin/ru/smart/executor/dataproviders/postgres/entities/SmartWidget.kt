package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import ru.smart.common.entities.DashboardWidgetType
import java.sql.Timestamp
import java.util.UUID
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id
import javax.persistence.Table
import javax.persistence.GeneratedValue
import javax.persistence.Enumerated
import javax.persistence.EnumType

@Entity
@Table(name = "smart_widgets")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartWidget(
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "widget_uuid", nullable = false)
    val widgetUUID: UUID = UUID.randomUUID(),

    @Column(name = "widget_type", nullable = false)
    @Enumerated(EnumType.STRING)
    var widgetType: DashboardWidgetType,

    @Column(name = "dashboard_uuid", nullable = false)
    val dashboardUUID: UUID,

    @Column(name = "created_by", nullable = true)
    var createdBy: String? = null,

) {
    @Column
    @CreationTimestamp
    lateinit var created: Timestamp
}

