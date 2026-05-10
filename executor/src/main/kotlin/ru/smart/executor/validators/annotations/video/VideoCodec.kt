package ru.smart.executor.validators.annotations.video

import javax.validation.Constraint
import kotlin.reflect.KClass

@MustBeDocumented
@Constraint(validatedBy = [VideoValidator::class])
@Target(AnnotationTarget.FIELD, AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class VideoCodec(
    val message: String = "Invalid video codec",
    val allowNull: Boolean = false,
    val fieldName: String,
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Any>> = []
)