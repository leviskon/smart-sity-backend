package ru.smart.identifier.usecases.company

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.identifier.dataproviders.postgres.repository.CompanyHistoryRepository
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.usecases.user.DeleteUserUsecase
import java.sql.Timestamp
import java.util.*

@Service
class DeleteCompanyUsecase(
    private val userRepository: UserRepository,
    private val companyHistoryRepository: CompanyHistoryRepository,
    private val translationService: TranslationService,
    private val deleteUserUsecase: DeleteUserUsecase,
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(companyUUID: String) {
        LOG.info("Execute DeleteCompanyUsecase with uuid:$companyUUID.")

        val companyHistory = companyHistoryRepository.findLastHistoryConfirmedByCompanyUUID(
            companyUUID = UUID.fromString(companyUUID)
        ).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.company.history.not.found.by.company.uuid", companyUUID))
        }

        val newHistory = companyHistory.copy(
            companyHistoryUUID = UUID.randomUUID(),
            deleted = true
        )

        newHistory.createdBy = companyHistory.companyName
        newHistory.created = Timestamp(DateTime.now().millis)

        companyHistoryRepository.save(newHistory)

        //TODO
        //val companyUsers = userRepository.findAllByCompanyUUID(UUID.fromString(companyUUID))

        //companyUsers.forEach { user ->
        //    deleteUserUsecase.execute(userUUID = user.userUUID.toString())
        //}
    }
}