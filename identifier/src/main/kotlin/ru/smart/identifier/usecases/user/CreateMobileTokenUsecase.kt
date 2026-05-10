package ru.smart.identifier.usecases.user

import org.springframework.stereotype.Service
import org.springframework.util.DigestUtils
import ru.smart.common.SmartException
import ru.smart.identifier.dataproviders.postgres.entities.ResetPasswordToken
import java.sql.Timestamp
import java.util.*

/**
 * Создание токена пользователя по sms
 * @date 22.06.2022
 * @author Savoskin
 */
@Service
class CreateMobileTokenUsecase {

    @Throws(SmartException::class)
    fun execute(userPhone: String, smsCode: String): ResetPasswordToken {
        val dateTime = Date()
        val resetToken = ResetPasswordToken(
            token = DigestUtils.md5DigestAsHex((smsCode + dateTime).byteInputStream()).uppercase(),
            isExpired = false,
            userEmail = null,
            userPhone = userPhone,
            userSms = smsCode,
            expiredAt = Timestamp(dateTime.time + 86400000)
        )
        resetToken.created = Timestamp(dateTime.time)
        resetToken.updated = Timestamp(dateTime.time)
        return resetToken
    }
}