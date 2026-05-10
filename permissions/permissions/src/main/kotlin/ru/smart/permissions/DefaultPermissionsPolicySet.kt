package ru.smart.permissions

import ru.smart.permissions.entities.policy.EnvironmentVar
import ru.smart.permissions.entities.policy.GlobalPolicy

@DslMarker
annotation class DefaultPolicySetMarker

@DefaultPolicySetMarker
fun GlobalPolicy.defaultPermissionsPolicySet() =
    policySet("PERMISSION") {
        policy("READ") {
            rule {
                condition(EnvironmentVar.userGroupName eq "ADMIN")
            }
            rule {
                condition(EnvironmentVar.userGroupName eq "USER")
            }
            rule {
                condition(EnvironmentVar.userGroupName eq "GUEST")
            }
            rule {
                condition(EnvironmentVar.userGroupName eq "CLIENT")
            }
        }
    }


@DefaultPolicySetMarker
fun GlobalPolicy.defaultDictionaryPolicySet() =
    policySet("DICTIONARY") {
        policy("READ") {
            rule {
                condition(EnvironmentVar.userGroupName eq "ADMIN")
            }
            rule {
                condition(EnvironmentVar.userGroupName eq "USER")
            }
            rule {
                condition(EnvironmentVar.userGroupName eq "GUEST")
            }
            rule {
                condition(EnvironmentVar.userGroupName eq "CLIENT")
            }
        }
    }

private val EnvironmentVar.Companion.userGroupName
    get() = EnvironmentVar("User.groupName")
