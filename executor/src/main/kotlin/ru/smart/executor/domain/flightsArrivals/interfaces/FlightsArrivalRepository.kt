package ru.smart.executor.domain.flightsArrivals.interfaces

import org.springframework.data.jpa.repository.JpaRepository
import ru.smart.executor.domain.flightsArrivals.entities.SmartFlightsArrival
import java.util.Optional
import java.util.UUID

interface FlightsArrivalRepository : JpaRepository<SmartFlightsArrival, UUID> {
    fun findTopByOrderByCreatedDesc(): Optional<SmartFlightsArrival>
}