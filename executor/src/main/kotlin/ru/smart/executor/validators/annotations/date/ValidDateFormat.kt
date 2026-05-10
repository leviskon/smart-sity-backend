package ru.smart.executor.validators.annotations.date

import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.Constraint
import kotlin.reflect.KClass

@Deprecated("ru.smart.common.api.utils.ValidDateFormat")
@Constraint(validatedBy = [DateValidatorAnnotation::class])
@Target(AnnotationTarget.FIELD, AnnotationTarget.PROPERTY_GETTER)
@Retention(AnnotationRetention.RUNTIME)
annotation class ValidDateFormat(
    val message: String = "Invalid date format. Please use yyyy-MM-dd.",
    val fieldName: String,
    val dateFormatPattern: String = ApiModelConstants.DATE_ISO_FORMAT,
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Any>> = []
)