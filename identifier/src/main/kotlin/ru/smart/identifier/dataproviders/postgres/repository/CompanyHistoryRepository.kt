package ru.smart.identifier.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.identifier.dataproviders.postgres.entities.CompanyHistory
import java.util.*

interface CompanyHistoryRepository : CrudRepository<CompanyHistory, UUID> {

    @Query(
        "SELECT * FROM smart_company_histories \n" +
                "WHERE company_uuid = :companyUUID \n" +
                "  AND company_confirmed = true \n" +
                "ORDER BY created desc LIMIT 1",
        nativeQuery = true
    )
    fun findLastHistoryConfirmedByCompanyUUID(companyUUID: UUID): Optional<CompanyHistory>

    @Query(
        "SELECT * FROM smart_company_histories \n" +
                "WHERE company_uuid = :companyUUID \n" +
                "ORDER BY created desc LIMIT 1",
        nativeQuery = true
    )
    fun findLastHistoryByCompanyUUID(companyUUID: UUID): Optional<CompanyHistory>

    @Query(
        "SELECT * FROM smart_company_histories \n" +
                "WHERE company_name = :companyName \n" +
                "  AND deleted = false \n" +
                "  AND company_confirmed = :companyConfirmed \n" +
                "ORDER BY created desc LIMIT 1",
        nativeQuery = true
    )
    fun findCompanyConfirmedByName(companyName: String, companyConfirmed: Boolean): Optional<CompanyHistory>

    @Query(
        "SELECT * FROM smart_company_histories \n" +
                "WHERE company_taxpayer_number = :companyTaxpayerNumber \n" +
                "  AND deleted = false \n" +
                "  AND company_confirmed = :companyConfirmed \n" +
                "ORDER BY created desc LIMIT 1",
        nativeQuery = true
    )
    fun findCompanyConfirmedByTaxpayerNumber(companyTaxpayerNumber: String, companyConfirmed: Boolean): Optional<CompanyHistory>
}