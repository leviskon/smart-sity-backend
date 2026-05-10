package ru.smart.common.permission

import org.apache.logging.log4j.LogManager
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Service
import ru.smart.common.SmartForbiddenException
import ru.smart.common.TranslationService
import ru.smart.common.grpc.gen.ABACPermissionObjectMsg
import ru.smart.common.identity.IdentityUtil
import ru.smart.common.identity.Initiator
import ru.smart.permissions.entities.PermissionDeniedException
import ru.smart.permissions.entities.context.FieldWithValue
import ru.smart.permissions.entities.context.PermissionContext
import ru.smart.permissions.entities.context.PermissionObject
import ru.smart.permissions.usecase.AssertPermissionUseCase
import ru.smart.permissions.usecase.CheckPermissionUseCase
import ru.smart.permissions.usecase.GetProhibitedFieldsForActionUseCase

@Lazy
@Service
class PermissionsClient(
    private val checkPermissionUseCase: CheckPermissionUseCase,
    private val assertPermissionUseCase: AssertPermissionUseCase,
    private val getProhibitedFieldsForActionUseCase: GetProhibitedFieldsForActionUseCase,
    private val translationService: TranslationService
) {
    private val log = LogManager.getLogger(this::class.java)

    fun assertPermissions(
        entity: String,
        action: String,
        abacPermissionObject: ABACPermissionObjectMsg
    ) = assertPermissions(entity, action, listOf(abacPermissionObject))

    fun assertPermissions(
        entity: String,
        action: String,
        abacPermissionObjects: Iterable<ABACPermissionObjectMsg>
    ) = assertPermissions(entity, action, abacPermissionObjects.toEntityPermissionObjects())


    fun assertPermissions(
        entity: String,
        action: String,
        entityPermissionObjects: List<PermissionObject.Entity> = emptyList()
    ) {
        //TODO EfficientInitiator null
        if (IdentityUtil.getEfficientInitiator().isSystem) {
            return
        }
        if (action == "LIST") {
            return
        }
        val context = Initiator.toPermissionContext(entityPermissionObjects = entityPermissionObjects)
        try {
            assertPermissionUseCase.execute(entity, action, context)
        } catch (e: IllegalArgumentException) {
            log.error("No policy ${entity}.${action} found, context = $context", e)
            throw SmartForbiddenException( translationService.translate("permission.denied"))
        } catch (e: PermissionDeniedException) {
            log.warn("Permission denied ${entity}.${action} found, context = $context", e)
            throw SmartForbiddenException( translationService.translate("permission.denied"))
        }
    }


    fun checkPermissions(
        entity: String,
        action: String,
        entityPermissionObjects: List<PermissionObject.Entity> = emptyList()
    ): Boolean {
        if (IdentityUtil.getEfficientInitiator().isSystem) {
            return true
        }
        if (action == "LIST") {
            return true
        }
        val context = Initiator.toPermissionContext(entityPermissionObjects = entityPermissionObjects)
        try {
            return checkPermissionUseCase.execute(entity, action, context)
        } catch (e: IllegalArgumentException) {
            log.error("No policy ${entity}.${action} found, context = $context", e)
            throw SmartForbiddenException( translationService.translate("permission.denied"))
        }
    }

    fun getProhibitedFields(
        entity: String,
        action: String,
        abacPermissionObject: ABACPermissionObjectMsg
    ) = getProhibitedFields(entity, action, listOf(abacPermissionObject))

    fun getProhibitedFields(
        entity: String,
        action: String,
        abacPermissionObjects: Iterable<ABACPermissionObjectMsg>
    ) = getProhibitedFields(entity, action, abacPermissionObjects.toEntityPermissionObjects())

    fun getProhibitedFields(
        entity: String,
        action: String,
        entityPermissionObjects: List<PermissionObject.Entity> = emptyList()
    ): List<String> {
        if (IdentityUtil.getEfficientInitiator().isSystem) {
            return emptyList()
        }

        val context = Initiator.toPermissionContext(entityPermissionObjects = entityPermissionObjects)

        return try {
            getProhibitedFieldsForActionUseCase.execute(entity, action, context)
        } catch (e: IllegalArgumentException) {
            log.error("No policy $entity.$action found, context = $context", e)
            throw SmartForbiddenException( translationService.translate("permission.denied"))
        } catch (e: PermissionDeniedException) {
            log.warn("Permission denied for $entity.$action, context = $context", e)
            throw SmartForbiddenException( translationService.translate("permission.denied"))
        }
    }
}

fun ABACPermissionObjectMsg.toEntityPermissionObject(): PermissionObject.Entity {
    if (!this.isInitialized) error("Uninitialized permission object")

    return PermissionObject.Entity(
        name = name,
        fields = fieldValues.fieldsMap.map { entry ->
            FieldWithValue(
                entry.key,
                entry.value
            )
        }
    )
}

fun Iterable<ABACPermissionObjectMsg>.toEntityPermissionObjects(): List<PermissionObject.Entity> =
    map(ABACPermissionObjectMsg::toEntityPermissionObject)

internal fun Initiator.toEnvironmentPermissionObject(): PermissionObject.Environment {
    return PermissionObject.Environment(
        name = "User",
        fields = listOf(
            FieldWithValue("uuid", userUUID),
            FieldWithValue("groupName", groupName)
        )
    )
}

internal fun Initiator.Companion.toPermissionContext(
    initiator: Initiator = IdentityUtil.getEfficientInitiator(),
    otherEnvironmentPermissionObjects: List<PermissionObject.Environment> = emptyList(),
    entityPermissionObjects: List<PermissionObject.Entity> = emptyList()
): PermissionContext {
    return initiator.toPermissionContext(otherEnvironmentPermissionObjects, entityPermissionObjects)
}

internal fun Initiator.toPermissionContext(
    otherEnvironmentPermissionObjects: List<PermissionObject.Environment> = emptyList(),
    entityPermissionObjects: List<PermissionObject.Entity> = emptyList()
): PermissionContext {
    return PermissionContext(
        entityPermissionObjects = entityPermissionObjects,
        environmentPermissionObjects = otherEnvironmentPermissionObjects + this.toEnvironmentPermissionObject()
    )
}

