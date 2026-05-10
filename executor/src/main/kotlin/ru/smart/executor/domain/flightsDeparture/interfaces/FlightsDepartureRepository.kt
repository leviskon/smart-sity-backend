package ru.smart.executor.domain.flightsDeparture.interfaces

import org.springframework.data.jpa.repository.JpaRepository
import ru.smart.executor.domain.flightsDeparture.entities.SmartFlightsDeparture
import java.util.Optional
import java.util.UUID

interface FlightsDepartureRepository : JpaRepository<SmartFlightsDeparture, UUID>  {
    fun findTopByOrderByCreatedDesc(): Optional<SmartFlightsDeparture>
}