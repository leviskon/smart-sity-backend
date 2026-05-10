package ru.smart.permissions

import ru.smart.permissions.entities.policy.Condition
import ru.smart.permissions.entities.policy.Field
import ru.smart.permissions.entities.policy.FieldPolicy
import ru.smart.permissions.entities.policy.GlobalPolicy
import ru.smart.permissions.entities.policy.Policy
import ru.smart.permissions.entities.policy.PolicySet
import ru.smart.permissions.entities.policy.Rule

@DslMarker
annotation class GlobalPolicyDslMarker

@DslMarker
annotation class PolicySetDslMarker

@DslMarker
annotation class PolicyDslMarker

@DslMarker
annotation class RuleDslMarker

@DslMarker
annotation class FieldPolicyDslMarker

@DslMarker
annotation class FieldDslMarker

@DslMarker
annotation class ConditionDslMarker

@GlobalPolicyDslMarker
fun globalPolicy(@GlobalPolicyDslMarker init: GlobalPolicy.() -> Unit): GlobalPolicy =
    GlobalPolicy().also { it.init() }

@FieldDslMarker
fun FieldPolicy.field(name: String, @FieldDslMarker init: Field.() -> Unit): Field {
    val field = Field(name)
    field.init()
    addField(field)
    return field
}

@RuleDslMarker
fun Field.rule(@RuleDslMarker init: Rule.() -> Unit): Rule {
    val rule = Rule()
    rule.init()
    addRule(rule)
    return rule
}

@PolicySetDslMarker
fun GlobalPolicy.policySet(target: String, @PolicySetDslMarker init: PolicySet.() -> Unit): PolicySet {
    val policySet = PolicySet(target)
    policySet.init()
    addPolicySet(policySet)
    return policySet
}

@FieldPolicyDslMarker
fun Policy.fieldPolicy(@FieldPolicyDslMarker init: FieldPolicy.() -> Unit): FieldPolicy {
    val fieldPolicy = FieldPolicy()
    fieldPolicy.init()
    this.fieldPolicy = fieldPolicy
    return fieldPolicy
}

@RuleDslMarker
fun Policy.rule(@RuleDslMarker init: Rule.() -> Unit): Rule {
    val rule = Rule()
    rule.init()
    addRule(rule)
    return rule
}

@PolicyDslMarker
fun PolicySet.policy(target: String, @PolicyDslMarker init: Policy.() -> Unit): Policy {
    val policy = Policy(target)
    policy.init()
    addPolicy(policy)
    return policy

}

@ConditionDslMarker
fun Rule.condition(@ConditionDslMarker condition: Condition) {
    addCondition(condition)
}
