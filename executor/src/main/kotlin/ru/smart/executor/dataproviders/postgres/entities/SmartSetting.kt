package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import org.jetbrains.annotations.NotNull
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import ru.smart.common.entities.DashboardSettingTypeEnum
import java.util.UUID
import javax.persistence.Entity
import javax.persistence.Table
import javax.persistence.Id
import javax.persistence.GeneratedValue
import javax.persistence.Column
import javax.persistence.Enumerated
import javax.persistence.EnumType

@Entity
@Table(name = "smart_dashboard_settings")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartSetting(

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "setting_uuid", unique = true, nullable = false)
    @NotNull
    val settingUUID: UUID = UUID.randomUUID(),

    @Column(name = "dashboard_uuid", nullable = false)
    @NotNull
    val dashboardUUID: UUID,

    @Column(name = "setting_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    val settingType: DashboardSettingTypeEnum,

    @Column(name = "setting_name", nullable = false)
    @NotNull
    var settingName: String,

    @Column(name = "setting_value", nullable = false)
    @NotNull
    var settingValue: String,

    @Column
    var createdBy: String? = null,

    @Column
    var updatedBy: String? = null

) : AbstractEntity()