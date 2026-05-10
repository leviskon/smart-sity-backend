package ru.smart.identifier.usecases.company

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.identifier.dataproviders.postgres.entities.Company
import ru.smart.identifier.dataproviders.postgres.entities.CompanyHistory
import ru.smart.identifier.dataproviders.postgres.repository.CompanyHistoryRepository
import ru.smart.identifier.dataproviders.postgres.repository.CompanyRepository
import ru.smart.identifier.entities.request.company.CreateCompanyApiRequest
import ru.smart.identifier.entities.response.company.CompanyApiModel
import ru.smart.identifier.util.toApiModel
import java.sql.Timestamp
import java.util.*

@Service
class CreateCompanyUsecase(
    private val companyRepository: CompanyRepository,
    private val companyHistoryRepository: CompanyHistoryRepository,
    private val translationService: TranslationService
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(
        request: CreateCompanyApiRequest,
        confirmed: Boolean
    ): CompanyApiModel {
        LOG.info("Execute CreateCompanyUsecase with request:$request")

        val company = Company(
            companyCode = request.companyCode
        )

        company.created = Timestamp(DateTime.now().millis)
        company.createdBy = request.companyName

        val newCompany = getTryToCreateCompany(request)

        val companyHistoryToCreate = CompanyHistory(
            companyUUID = newCompany.companyUUID,
            companyName = request.companyName,
            companyNote = request.companyNote,
            companyStatus = request.companyStatus ?: "ACTIVE",
            companyAddress = request.companyAddress,
            companyLegalAddress = request.companyLegalAddress,
            companyKindOfActivity = request.companyKindOfActivity,
            companyFormOfOrganization = request.companyFormOfOrganization,
            companyTaxpayerNumber = request.companyTaxpayerNumber,
            companyConfirmed = confirmed
        )
        companyHistoryToCreate.createdBy = request.companyName
        companyHistoryToCreate.created = Timestamp(DateTime.now().millis)

        companyHistoryRepository.save(companyHistoryToCreate)

        return newCompany.toApiModel(companyHistoryToCreate)
    }

    /**
     * Попытка создания новой компании
     */
    private fun getTryToCreateCompany(request: CreateCompanyApiRequest): Company {

        val companyList = companyRepository.findAllByCompanyCode(request.companyCode)
        for (company in companyList) {
            val history = companyHistoryRepository.findLastHistoryByCompanyUUID(company.companyUUID)
            if (history.isPresent && !history.get().deleted) {
                throw SmartValidationException(
                    message = translationService.translate("validation.company.registry"),
                    fieldValidationDetails = listOf(
                        ExceptionFieldValidationDetail(
                            fieldName = "companyCode",
                            message = translationService.translate("validation.company.registry.detailed")
                        )
                    )
                )
            }
        }

        // Создание новой компании
        val companyToCreate = Company(
            companyCode = request.companyCode,
        )
        companyToCreate.createdBy = request.companyCode
        companyToCreate.created = Timestamp(DateTime.now().millis)
        return companyRepository.save(companyToCreate)
    }

}