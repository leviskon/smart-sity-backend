package ru.smart.identifier.usecases.user

import org.springframework.stereotype.Service
import org.springframework.util.DigestUtils
import ru.smart.common.SmartException
import ru.smart.identifier.dataproviders.postgres.entities.ResetPasswordToken
import java.sql.Timestamp
import java.util.*

@Service
class CreateResetEmailTokenUsecase {

    @Throws(SmartException::class)
    fun execute(newEmail: String, userEmail: String, codeReset: String): ResetPasswordToken {
        val dateTime = Date()
        val resetToken = ResetPasswordToken(
            token = DigestUtils.md5DigestAsHex((codeReset + dateTime).byteInputStream()).uppercase(),
            isExpired = false,
            userEmail = userEmail,
            newEmail = newEmail,
            userPhone = null,
            userSms = codeReset,
            expiredAt = Timestamp(dateTime.time + 86400000)
        )
        resetToken.created = Timestamp(dateTime.time)
        resetToken.updated = Timestamp(dateTime.time)
        return resetToken
    }
}