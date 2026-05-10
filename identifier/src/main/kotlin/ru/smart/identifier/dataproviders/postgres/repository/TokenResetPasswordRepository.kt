package ru.smart.identifier.dataproviders.postgres.repository

import org.springframework.data.repository.CrudRepository
import ru.smart.identifier.dataproviders.postgres.entities.ResetPasswordToken
import java.sql.Timestamp

interface TokenResetPasswordRepository : CrudRepository<ResetPasswordToken, Long> {

    fun findDistinctFirstByTokenAndExpiredAtIsAfterOrderByCreatedDesc(token: String, currentTime: Timestamp): ResetPasswordToken?

    fun findDistinctLastByUserPhoneAndUserSmsAndExpiredAtIsAfterOrderByCreatedDesc(userPhone: String, sms: String, currentTime: Timestamp): ResetPasswordToken?

    fun findDistinctLastByUserEmailAndUserSmsAndExpiredAtIsAfterOrderByCreatedDesc(
        userEmail: String,
        userSms: String,
        currentTime: Timestamp
    ) : ResetPasswordToken?
}
