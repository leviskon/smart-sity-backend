package ru.smart.executor.domain.flightsArrivals.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.JsonNode
import com.vladmihalcea.hibernate.type.json.JsonBinaryType
import org.hibernate.annotations.Type
import org.hibernate.annotations.TypeDef
import ru.smart.common.domain.dataproviders.postgres.entities.DomainEntity
import java.security.MessageDigest
import java.util.UUID
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Table

@TypeDef(name = "jsonb", typeClass = JsonBinaryType::class)
@Entity
@Table(name = "smart_flights_arrivals")
@JsonIgnoreProperties(ignoreUnknown = true)
open class SmartFlightsArrival private constructor(
    ru: JsonNode?,
    en: JsonNode?,
    kg: JsonNode?,
    ruHash: String?,
    enHash: String?,
    kgHash: String?
) : DomainEntity<UUID>(UUID.randomUUID()) {
    @Type(type = "jsonb")
    @Column(name = "flights_arrival_ru", columnDefinition = "jsonb")
    open var ru: JsonNode? = ru
        protected set

    @Type(type = "jsonb")
    @Column(name = "flights_arrival_en", columnDefinition = "jsonb")
    open var en: JsonNode? = en
        protected set

    @Type(type = "jsonb")
    @Column(name = "flights_arrival_kg", columnDefinition = "jsonb")
    open var kg: JsonNode? = kg
        protected set

    @Column(name = "flights_arrival_ru_hash")
    open var ruHash: String? = ruHash
        protected set

    @Column(name = "flights_arrival_en_hash")
    open var enHash: String? = enHash
        protected set

    @Column(name = "flights_arrival_kg_hash")
    open var kgHash: String? = kgHash
        protected set

    companion object {
        fun create(
            ru: JsonNode?,
            en: JsonNode?,
            kg: JsonNode?,
        ) : SmartFlightsArrival {
            return SmartFlightsArrival(
                ru = ru,
                en = en,
                kg = kg,
                ruHash = ru?.let { hashJson(it) },
                enHash = en?.let { hashJson(it) },
                kgHash = kg?.let { hashJson(it) },
            )
        }

        private fun hashJson(node: JsonNode): String {
            val bytes = node.toString().toByteArray(Charsets.UTF_8)
            return MessageDigest.getInstance("SHA-256")
                .digest(bytes)
                .joinToString("") { "%02x".format(it) }
        }
    }

    fun isEqual(new: SmartFlightsArrival) =
        ruHash == new.ruHash && enHash == new.enHash && kgHash == new.kgHash
}