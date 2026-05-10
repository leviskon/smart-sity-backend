package ru.smart.identifier.usecases.company

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.grpc.gen.CompanyResponseMsg
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.common.toMsg
import ru.smart.identifier.dataproviders.postgres.repository.CompanyHistoryRepository
import ru.smart.identifier.dataproviders.postgres.repository.CompanyRepository
import java.util.*

/**
 * Получение proto-объекта для передачи IdentifierController-у
 */

@Service
class GetCompanyGrpcUsecase(
    private val getCompanyUsecase: GetCompanyUsecase,
    private val companyRepository: CompanyRepository,
    private val companyHistoryRepository: CompanyHistoryRepository,
    private val translationService: TranslationService,
) {
    private val LOG = LogManager.getLogger(this::class.java)

    fun execute(request: UuidRequestMsg): CompanyResponseMsg {
        LOG.info("Execute GetCompanyGrpcUsecase with uuid:${request.uuid}.")

        val uuid = UUID.fromString(request.uuid)
        val company = companyRepository.findById(uuid).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.company.not.found.by.uuid", request.uuid))
        }

        val companyHistory = companyHistoryRepository.findLastHistoryConfirmedByCompanyUUID(uuid).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.company.history.not.found.by.company.uuid", request.uuid))
        }

        return CompanyResponseMsg
            .newBuilder()
            .setCompanyUUID(company.companyUUID.toString())
            .setCompanyCode(company.companyCode)
            .setCompanyName(companyHistory.companyName)
            .setCompanyNote(companyHistory.companyNote.toMsg())
            .setCompanyLogoFileUUID(companyHistory.companyLogoFileUUID.toMsg())
            .setCompanyStatus(companyHistory.companyStatus.toMsg())
            .setCompanyAddress(companyHistory.companyAddress.toMsg())
            .setCompanyLegalAddress(companyHistory.companyLegalAddress)
            .setCompanyKindOfActivity(companyHistory.companyKindOfActivity.toMsg())
            .setCompanyFormOfOrganization(companyHistory.companyFormOfOrganization.toMsg())
            .setCompanyTaxpayerNumber(companyHistory.companyTaxpayerNumber.toMsg())
            .build()
    }

}