package ru.smart.executor.domain.dashboard.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import ru.smart.common.entities.DashboardTypeEnum
import java.util.UUID
import javax.persistence.Entity
import javax.persistence.Table
import javax.persistence.Id
import javax.persistence.Column
import javax.persistence.GeneratedValue
import javax.persistence.Enumerated
import javax.persistence.EnumType
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_dashboards")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartDashboard(

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "dashboard_uuid", unique = true)
    @NotNull
    val dashboardUUID: UUID = UUID.randomUUID(),

    @Column(name = "user_uuid")
    val userUUID: UUID,

    @Column(name = "dashboard_user_uuid")
    val dashboardUserUUID: UUID,

    @Column(name = "dashboard_schedule_uuid")
    var scheduleUUID: UUID? = null,

    @Column(name = "solution_uuid", nullable = true)
    var publishedSolutionUUID: UUID? = null,

    @Column(name = "dashboard_width")
    var dashboardWidth: Int,

    @Column(name = "dashboard_height")
    var dashboardHeight: Int,

    @Column(name = "dashboard_code")
    var dashboardCode: String,

    @Column(name = "dashboard_name")
    var dashboardName: String,

    @Column(name = "dashboard_payload")
    var dashboardPayload: String? = null,

    @Column(name = "dashboard_type")
    @Enumerated(EnumType.STRING)
    val dashboardType: DashboardTypeEnum,

    @Column(name = "dashboard_deleted")
    var dashboardDeleted: Boolean = false,

    @Column
    var createdBy: String? = null,

    @Column
    var updatedBy: String? = null,

): AbstractEntity()
