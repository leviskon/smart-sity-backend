package ru.smart.common.errors

import ru.smart.common.TranslationService
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartLockedException
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartForbiddenException

object Errors {

    lateinit var translationService: TranslationService

    fun init(translationService: TranslationService) {
        this.translationService = translationService
    }

    fun <T>get(
        code: ErrorCode,
        message: String = "",
        vararg args: String
    ) : Result<T> {
        val translated = translationService.translate(message, *args)

        return when(code) {
            ErrorCode.NOT_FOUND -> Result.failure(SmartNotFoundException(translated))
            ErrorCode.BAD_REQUEST -> Result.failure(SmartBadRequestException(translated))
            ErrorCode.FORBIDDEN -> Result.failure(SmartForbiddenException(translated))
            ErrorCode.LOCKED -> Result.failure(SmartLockedException(translated))
        }
    }
}
