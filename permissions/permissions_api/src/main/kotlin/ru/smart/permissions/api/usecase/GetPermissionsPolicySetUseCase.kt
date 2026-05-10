package ru.smart.permissions.api.usecase

import org.springframework.stereotype.Service
import ru.smart.permissions.api.entities.ConditionModelApiResponse
import ru.smart.permissions.api.entities.FieldPolicyModelApiResponse
import ru.smart.permissions.api.entities.FieldRuleModelApiResponse
import ru.smart.permissions.api.entities.OperandModelApiResponse
import ru.smart.permissions.api.entities.PermissionResponse
import ru.smart.permissions.api.entities.PolicyModelApiResponse
import ru.smart.permissions.api.entities.PolicySetModelApiResponse
import ru.smart.permissions.api.entities.RuleModelApiResponse
import ru.smart.permissions.entities.policy.Arg
import ru.smart.permissions.entities.policy.Condition
import ru.smart.permissions.entities.policy.Field
import ru.smart.permissions.entities.policy.GlobalPolicy
import ru.smart.permissions.entities.policy.Policy
import ru.smart.permissions.entities.policy.PolicySet
import ru.smart.permissions.entities.policy.Rule
import ru.smart.permissions.usecase.GlobalPolicyProvider
import java.util.UUID

@Service
class GetPermissionsPolicySetUseCase(
    private val globalPolicyProvider: GlobalPolicyProvider
) {
//    private val LOG = LogManager.getLogger(this::class.java)

    // TODO учитывать роль для которой необходимо вернуть permissions
    fun execute(): PermissionResponse {
//        LOG.info("Execute GetPermissionsPolicySetUseCase")
        val policySets = globalPolicyProvider.globalPolicy.toPermissionPolicySetResponse()
        return PermissionResponse(policySets)
    }
}

private fun GlobalPolicy.toPermissionPolicySetResponse() = sets.map(PolicySet::toApi)

private fun PolicySet.toApi(): PolicySetModelApiResponse {
    val policySetUuid = hashCodeAsUuid()

    val permissionPolicies = policies.map { policy ->
        policy.toApi(policySetUuid)
    }

    return PolicySetModelApiResponse(
        uuid = policySetUuid,
        target = target,
        policies = permissionPolicies,
        policyCombineAlgorithm = policyCombineAlgorithm,
        obligation = obligation,
        advice = advice
    )
}

private fun Policy.toApi(policySetUuid: String): PolicyModelApiResponse {
    val policyUuid = this.hashCodeAsUuid()

    val rules = rules.map { rule ->
        rule.toPermissionRule(policyUuid, target)
    }

    val fields = fieldPolicy.fields.map { field ->
        field.toApi(policyUuid, target)
    }

    return PolicyModelApiResponse(
        uuid = policyUuid,
        policySetUUID = policySetUuid,
        target = target,
        rules = rules,
        fields = fields,
        ruleCombineAlgorithm = ruleCombineAlgorithm,
        obligation = obligation,
        advice = advice
    )
}

private fun Field.toApi(policyUuid: String, target: String): FieldPolicyModelApiResponse {
    val fieldRules = rules.map { rule ->
        rule.toFieldPermissionRule(policyUuid, target)
    }

    return FieldPolicyModelApiResponse(
        uuid = hashCodeAsUuid(),
        advice = advice,
        policyUUID = policyUuid,
        obligation = obligation,
        fieldRules = fieldRules,
        field = field
    )
}

private fun Rule.toFieldPermissionRule(fieldPolicyUuid: String, target: String): FieldRuleModelApiResponse {
    val ruleUuid = hashCodeAsUuid()

    return FieldRuleModelApiResponse(
        uuid = ruleUuid,
        fieldPolicyUUID = fieldPolicyUuid,
        target = target,
        conditions = conditions.toApi(ruleUuid),
        effect = effect,
        obligation = obligation,
        advice = advice
    )
}

private fun List<Condition>.toApi(ruleUuid: String): List<ConditionModelApiResponse> = map { it.toApi(ruleUuid) }

private fun Condition.toApi(ruleUuid: String): ConditionModelApiResponse {
    val conditionUuid = hashCodeAsUuid()

    return ConditionModelApiResponse(
        uuid = conditionUuid,
        ruleUUID = ruleUuid,
        operandLeft = left.toApi(conditionUuid),
        operandRight = right.toApi(conditionUuid),
        compareType = type.name,
        advice = advice
    )
}


private fun Arg.toApi(conditionUuid: String) =
    OperandModelApiResponse(
        uuid = hashCodeAsUuid(),
        conditionUUID = conditionUuid,
        value = value,
        type = name
    )

private fun Rule.toPermissionRule(policyUuid: String, target: String): RuleModelApiResponse {
    val ruleUuid = hashCodeAsUuid()

    return RuleModelApiResponse(
        uuid = ruleUuid,
        target = target,
        policyUUID = policyUuid,
        conditions = conditions.toApi(ruleUuid),
        effect = effect,
        obligation = obligation,
        advice = advice
    )
}

/// region Property Extensions

private fun Any.hashCodeAsUuid(): String {
    val hashCode = hashCode()
    val uuid = UUID.nameUUIDFromBytes(byteArrayOf(hashCode.toByte()))
    return uuid.toString()
}

private const val DEFAULT_OBLIGATION = ""
private const val DEFAULT_ADVICE = ""
private const val DEFAULT_EFFECT = "PERMIT"

/// region Field

private val Field.obligation: String
    get() = DEFAULT_OBLIGATION

private val Field.advice: String
    get() = DEFAULT_ADVICE

/// endregion

/// region Rule

private val Rule.advice: String
    get() = DEFAULT_ADVICE

private val Rule.obligation: String
    get() = DEFAULT_OBLIGATION

private val Rule.effect: String
    get() = DEFAULT_EFFECT

/// endregion

/// region Condition

private val Condition.advice: String
    get() = DEFAULT_ADVICE

/// endregion

/// region PolicySet

private val PolicySet.advice: String
    get() = DEFAULT_ADVICE

private val PolicySet.obligation: String
    get() = DEFAULT_OBLIGATION

private val PolicySet.policyCombineAlgorithm: String
    get() = "OR"

/// endregion

/// region Policy

private val Policy.advice: String
    get() = DEFAULT_ADVICE

private val Policy.obligation: String
    get() = DEFAULT_OBLIGATION

private val Policy.ruleCombineAlgorithm: String
    get() = "OR"

/// endregion

/// endregion
