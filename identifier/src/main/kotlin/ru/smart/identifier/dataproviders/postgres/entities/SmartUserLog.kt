package ru.smart.identifier.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.logger.LogEventTypeEnum
import java.sql.Timestamp
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.Id
import javax.persistence.Table
import javax.validation.constraints.NotNull
import java.util.*
import javax.persistence.EnumType
import javax.persistence.Enumerated

@Entity
@Table(name = "smart_user_log")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartUserLog (

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "log_uuid", unique = true)
    @NotNull
    val logUUID: UUID = UUID.randomUUID(),

    @Column(name = "log_user_uuid")
    val logUserUUID: String,

    @Column(name = "log_payload")
    val logPayload: String,

    @Column(name = "log_event_type")
    @Enumerated(EnumType.STRING)
    val logEventType: LogEventTypeEnum,

    @Column(name = "log_created")
    @CreationTimestamp
    val logCreated: Timestamp
)
