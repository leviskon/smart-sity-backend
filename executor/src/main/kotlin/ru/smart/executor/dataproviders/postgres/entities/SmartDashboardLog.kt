package ru.smart.executor.dataproviders.postgres.entities

import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.entities.DashboardLogEventTypeEnum
import java.sql.Timestamp
import java.time.LocalDate
import java.util.UUID
import javax.persistence.Entity
import javax.persistence.Id
import javax.persistence.Table
import javax.persistence.GeneratedValue
import javax.persistence.Column
import javax.persistence.Enumerated
import javax.persistence.EnumType
import javax.validation.constraints.NotNull


@Entity
@Table(name = "smart_dashboard_logs")
data class SmartDashboardLog(

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "log_uuid", unique = true, nullable = false)
    @NotNull
    val logUUID: UUID = UUID.randomUUID(),

    @Column(name = "content_uuid", nullable = true)
    val contentUUID: UUID? = null,

    @Column(name = "dashboard_uuid", nullable = false)
    @NotNull
    val dashboardUUID: UUID,

    @Column(name = "log_event_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    val logEventType: DashboardLogEventTypeEnum,

    @Column(name = "log_payload", nullable = false)
    @NotNull
    val logPayload: String,

    @Column(name = "log_content_show_date", nullable = true)
    val logContentShowDate: LocalDate? = null

) {
    @Column(name = "log_created")
    @CreationTimestamp
    lateinit var logCreated: Timestamp
}