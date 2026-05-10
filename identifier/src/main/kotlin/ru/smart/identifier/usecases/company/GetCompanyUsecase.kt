package ru.smart.identifier.usecases.company

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.permission.PermissionsClient
import ru.smart.identifier.dataproviders.postgres.repository.CompanyHistoryRepository
import ru.smart.identifier.dataproviders.postgres.repository.CompanyRepository
import ru.smart.identifier.entities.response.company.CompanyApiModel
import ru.smart.identifier.usecases.user.GetUserFromContextUsecase
import ru.smart.identifier.util.toApiModel
import java.util.*

/**
 * Получение компании
 */

@Service
class GetCompanyUsecase(
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val companyRepository: CompanyRepository,
    private val companyHistoryRepository: CompanyHistoryRepository,
    private val translationService: TranslationService,
    private val permissionsClient: PermissionsClient
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(companyUUID: String): CompanyApiModel {
        LOG.info("Execute GetCompanyUsecase with uuid:$companyUUID.")

        val user = getUserFromContextUsecase.execute()
        permissionsClient.assertPermissions(
            entity = "USER",
            action = "READ",
            abacPermissionObject = user.toPermissionObject()
        )

        val uuid = UUID.fromString(companyUUID)
        val company = companyRepository.findById(uuid).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.company.not.found.by.uuid", companyUUID))
        }

        val companyHistory = companyHistoryRepository.findLastHistoryConfirmedByCompanyUUID(uuid).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.company.history.not.found.by.company.uuid", companyUUID))
        }

        return company.toApiModel(companyHistory)
    }
}