package ru.smart.identifier.usecases.company

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.identifier.dataproviders.postgres.entities.CompanyHistory
import ru.smart.identifier.dataproviders.postgres.repository.CompanyHistoryRepository
import ru.smart.identifier.dataproviders.postgres.repository.CompanyRepository
import ru.smart.identifier.entities.request.company.UpdateCompanyApiRequest
import ru.smart.identifier.entities.response.company.CompanyApiModel
import ru.smart.identifier.util.toApiModel
import java.sql.Timestamp
import java.util.*

@Service
class UpdateCompanyUsecase(
    private val companyRepository: CompanyRepository,
    private val companyHistoryRepository: CompanyHistoryRepository,
    private val translationService: TranslationService,
) {
    private val LOG = LogManager.getLogger(this::class.java)

    fun execute(companyUUID: String, request: UpdateCompanyApiRequest): CompanyApiModel {
        LOG.info("Execute UpdateCompanyUsecase with request:$request")

        val uuid = UUID.fromString(companyUUID)
        val company = companyRepository.findById(uuid).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.company.not.found.by.uuid", companyUUID))
        }

        val companyHistory = companyHistoryRepository.findLastHistoryConfirmedByCompanyUUID(uuid).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.company.history.not.found.by.company.uuid", companyUUID))
        }

        if (companyHistory.deleted) {
            throw SmartNotFoundException(translationService.translate("validation.company.has.been.deleted", companyUUID))
        }

        if (notChanges(request, companyHistory)) {
            return company.toApiModel(companyHistory)
        }

        val newCompanyHistory = CompanyHistory(
            companyUUID = UUID.fromString(companyUUID),
            companyAddress = request.companyAddress ?: companyHistory.companyAddress,
            companyName = request.companyName ?: companyHistory.companyName,
            companyNote = request.companyNote ?: companyHistory.companyNote,
            companyKindOfActivity = request.companyKindOfActivity ?: companyHistory.companyKindOfActivity,
            companyFormOfOrganization = request.companyFormOfOrganization ?: companyHistory.companyFormOfOrganization,
            companyTaxpayerNumber = request.companyTaxpayerNumber ?: companyHistory.companyTaxpayerNumber,
            companyLegalAddress = request.companyLegalAddress ?: companyHistory.companyLegalAddress,
            companyStatus = companyHistory.companyStatus,
            companyConfirmed = companyHistory.companyConfirmed
        )
        newCompanyHistory.createdBy = companyHistory.companyName
        newCompanyHistory.created = Timestamp(DateTime.now().millis)

        companyHistoryRepository.save(newCompanyHistory)

        return company.toApiModel(newCompanyHistory)
    }

    private fun notChanges(request: UpdateCompanyApiRequest, companyHistory: CompanyHistory): Boolean {
        if(
            request.companyAddress != companyHistory.companyAddress ||
            request.companyName != companyHistory.companyName ||
            request.companyNote != companyHistory.companyNote ||
            request.companyKindOfActivity != companyHistory.companyKindOfActivity ||
            request.companyFormOfOrganization != companyHistory.companyFormOfOrganization ||
            request.companyTaxpayerNumber != companyHistory.companyTaxpayerNumber ||
            request.companyLegalAddress != companyHistory.companyLegalAddress
        ) {
            return false
        }
        return true
    }
}