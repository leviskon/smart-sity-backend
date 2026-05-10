package ru.smart.common.api.utils

import javax.validation.Constraint
import kotlin.reflect.KClass

@MustBeDocumented
@Constraint(validatedBy = [FileExtensionValidator::class])
@Target(AnnotationTarget.FIELD, AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class FileExtension(
    val message: String = "Invalid file extension",
    val extensions: FileType = FileType.IMAGE,
    val allowNull: Boolean = false,
    val fieldName: String,
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Any>> = []
) {
    enum class FileType {
        IMAGE,
        VIDEO
    }
}