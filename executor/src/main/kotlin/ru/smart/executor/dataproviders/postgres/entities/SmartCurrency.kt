package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.util.UUID
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.Id
import javax.persistence.Table
import javax.persistence.Column
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_currencies")
@JsonIgnoreProperties(ignoreUnknown = true)
data class SmartCurrency(

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "currency_uuid", unique = true)
    @NotNull
    val currencyUUID: UUID = UUID.randomUUID(),

    @Column(name = "currency_eur")
    val currencyEur: Double,

    @Column(name = "currency_rub")
    val currencyRub: Double,

    @Column(name = "currency_kzt")
    val currencyKzt: Double,

    @Column(name = "currency_usd")
    val currencyUsd: Double,

) : AbstractEntity()