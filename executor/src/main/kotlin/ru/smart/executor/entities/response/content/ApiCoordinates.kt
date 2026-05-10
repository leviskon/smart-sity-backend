package ru.smart.executor.entities.response.content

import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import ru.smart.executor.util.ApiCoordinateDeserializer
import ru.smart.executor.util.ApiCoordinateSerializer

@JsonSerialize(using = ApiCoordinateSerializer::class)
@JsonDeserialize(using = ApiCoordinateDeserializer::class)
data class ApiCoordinates(
    val latitude: Double?,
    val longitude: Double?
)
