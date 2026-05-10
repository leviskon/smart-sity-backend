package ru.smart.executor.validators.annotations.video

import org.springframework.web.multipart.MultipartFile
import ru.smart.common.SmartBadRequestException
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import java.nio.file.Files
import java.nio.file.Path
import javax.validation.ConstraintValidator
import javax.validation.ConstraintValidatorContext
import kotlin.io.path.deleteIfExists

class VideoValidator(
    private val translationService: TranslationService,
    private val codecValidator: VideoCodecValidator
) : ConstraintValidator<VideoCodec, MultipartFile> {

    private var allowNull: Boolean = false
    private lateinit var fieldName: String

    override fun initialize(constraintAnnotation: VideoCodec) {
        allowNull = constraintAnnotation.allowNull
        fieldName = constraintAnnotation.fieldName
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

        val tmp: Path = Files.createTempFile("codec_check_", ".tmp")
        try {
            file.transferTo(tmp)
            codecValidator.assertVideoCodec(tmp)
            return true
        } catch (e: SmartBadRequestException) {
            throw ValidationFieldException(
                translationService.translate("validation.custom.error"),
                listOf(
                    FieldValidationMessage(
                        ApiErrorType.VALIDATION,
                        e.message ?: "",
                        fieldName
                    )
                )
            )
        } finally {
            tmp.deleteIfExists()
        }
    }
}