package ru.smart.executor.config

import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Component
import ru.smart.executor.permissions.ExecutorGlobalPolicyProvider
import ru.smart.permissions.entities.policy.GlobalPolicy
import ru.smart.permissions.usecase.GlobalPolicyProvider

@Primary
@Component
class ExecutorPolicyProvider(
    executorGlobalPolicyProvider: ExecutorGlobalPolicyProvider
) : GlobalPolicyProvider {

    override val globalPolicy: GlobalPolicy = GlobalPolicy.build(
        executorGlobalPolicyProvider.globalPolicy
    )

}
