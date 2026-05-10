package ru.smart.common.api.utils

import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.common.entities.FileTypeEnum
import javax.validation.ConstraintValidator
import javax.validation.ConstraintValidatorContext

@Component
class FileExtensionValidator(
    private val translationService: TranslationService
) : ConstraintValidator<FileExtension, MultipartFile> {

    private lateinit var allowedExtensions: Array<String>
    private var allowNull: Boolean = false
    private var fieldName: String = ""

    override fun initialize(constraintAnnotation: FileExtension) {
        allowedExtensions = if (constraintAnnotation.extensions == FileExtension.FileType.IMAGE) {
            FileTypeEnum.getImages()
        } else {
            FileTypeEnum.getVideos()
        }
        fieldName = constraintAnnotation.fieldName
        allowNull = constraintAnnotation.allowNull
    }

    override fun isValid(file: MultipartFile?, context: ConstraintValidatorContext): Boolean {

         if (file == null) {

            if (!allowNull) {
                throw ValidationFieldException(
                    translationService.translate("validation.custom.error"),
                    listOf(
                        FieldValidationMessage(
                            ApiErrorType.VALIDATION,
                            translationService.translate("validation.dashboard.file.required"),
                            fieldName
                        )
                    )
                )
            }

            return true
        }

        val fileName = file.originalFilename ?: return false
        val isValid = allowedExtensions.any { fileName.endsWith(it, ignoreCase = true) }

        if (!isValid) {
            throw ValidationFieldException(
                translationService.translate("validation.custom.error"),
                listOf(
                    FieldValidationMessage(
                        ApiErrorType.VALIDATION,
                        translationService.translate(
                            "validation.dashboard.file.invalid.by.type",
                            allowedExtensions.joinToString(", ")
                        ),
                        fieldName
                    )
                )
            )
        }

        return true
    }
}