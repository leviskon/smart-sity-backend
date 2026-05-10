import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Component
import ru.smart.identifier.permissions.IdentifierGlobalPolicyProvider
import ru.smart.permissions.entities.policy.GlobalPolicy
import ru.smart.permissions.usecase.GlobalPolicyProvider

@Primary
@Component
class IdentifierPolicyProvider(
    identifierGlobalPolicyProvider: IdentifierGlobalPolicyProvider
) : GlobalPolicyProvider {

    override val globalPolicy: GlobalPolicy = GlobalPolicy.build(
        identifierGlobalPolicyProvider.globalPolicy
    )

}
