package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.repository.CrudRepository
import ru.smart.executor.dataproviders.postgres.entities.SmartCurrency
import java.util.Optional
import java.util.UUID

interface CurrencyRepository : CrudRepository<SmartCurrency, UUID> {

    fun findTop1ByOrderByCreatedDesc() : Optional<SmartCurrency>

}