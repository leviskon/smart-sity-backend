package ru.smart.common

import org.apache.logging.log4j.LogManager

abstract class AbstractValidator<T> {

    abstract fun validateRequest(request: T)

    private val LOG = LogManager.getLogger(AbstractValidator::class.java)
    protected var isValid = true

    fun failure(invalidObjectName: String, invalidObject: String, invalidField: String) {
        isValid = false
        LOG.error("$invalidObjectName $invalidObject in not valid due to $invalidField")
        throw SmartValidationException(
            message = "$invalidObjectName $invalidObject in not valid due to $invalidField"
        )
    }

    fun logMessage(invalidObjectName: String, invalidObject: String, invalidField: String) =
        failure(invalidObjectName, invalidObject, invalidField)
}
