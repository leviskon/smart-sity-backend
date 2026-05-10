package ru.smart.executor.entities.response.currency

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class CurrencyApiModel(

    @JsonProperty("id")
    val id: Long,

    @JsonProperty("created_at")
    val createdAt: String,

    @JsonProperty("updated_at")
    val updatedAt: String,

    @JsonProperty("is_current")
    val isCurrent: Int,

    @JsonProperty("usd")
    val usd: Double,

    @JsonProperty("eur")
    val eur: Double,

    @JsonProperty("kzt")
    val kzt: Double,

    @JsonProperty("rub")
    val rub: Double,
)