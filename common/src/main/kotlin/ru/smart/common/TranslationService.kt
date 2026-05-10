package ru.smart.common

import org.springframework.context.MessageSource
import org.springframework.context.annotation.Lazy
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.stereotype.Service
import java.util.*

@Service
open class TranslationService(
    @Lazy val messagesSource: MessageSource
) {

    open fun translate(label: String): String {
        return try {
            messagesSource.getMessage(label, null, LocaleContextHolder.getLocale())
        } catch (ex:Exception) {
            label
        }
    }

    open fun translate(label: String, locale: Locale): String {
        return try {
            messagesSource.getMessage(label, null, locale)
        } catch (ex:Exception) {
            label
        }
    }

    open fun translate(label: String, vararg args: Any): String {
        return try {
            messagesSource.getMessage(label, args, LocaleContextHolder.getLocale())
        } catch (ex:Exception) {
            label
        }
    }
}
