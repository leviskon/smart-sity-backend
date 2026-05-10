package ru.smart.permissions.usecase

import org.springframework.stereotype.Service
import ru.smart.permissions.entities.PermissionDeniedException
import ru.smart.permissions.entities.context.PermissionContext

@Service
class AssertPermissionUseCase(
    private val checkPermissionUseCase: CheckPermissionUseCase
) {

    @Throws(IllegalArgumentException::class, PermissionDeniedException::class)
    fun execute(
        entity: String,
        action: String,
        context: PermissionContext
    ) {
        val isAnyPolicyPermitted = checkPermissionUseCase.execute(entity, action, context)

        if (!isAnyPolicyPermitted) {
            throw PermissionDeniedException()
        }
    }

}


