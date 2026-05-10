package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import java.util.UUID
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.Table
import javax.persistence.Id
import javax.validation.constraints.NotNull
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.time.LocalDateTime

@Entity
@Table(name = "smart_weathers")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartWeather(

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "weather_uuid", unique = true)
    @NotNull
    val weatherUUID: UUID = UUID.randomUUID(),

    @Column(name = "weather_date_time_unix")
    val weatherDateTimeUnix: Int,

    @Column(name = "weather_date_time")
    val weatherDateTime: LocalDateTime,

    @Column(name = "weather_temp")
    val weatherTemp: Double,

    @Column(name = "weather_temp_min")
    val weatherTempMin: Double,

    @Column(name = "weather_temp_max")
    val weatherTempMax: Double,

    @Column(name = "weather_icon")
    val weatherIcon: String,

    @Column(name = "weather_description")
    val weatherDescription: String,

    ) : AbstractEntity()