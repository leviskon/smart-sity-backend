package ru.smart.identifier.dataproviders.postgres.repository

import org.springframework.data.repository.CrudRepository
import ru.smart.identifier.dataproviders.postgres.entities.Company
import java.util.*

interface CompanyRepository : CrudRepository<Company, UUID> {
    fun findAllByCompanyCode(companyCode: String): List<Company>
}