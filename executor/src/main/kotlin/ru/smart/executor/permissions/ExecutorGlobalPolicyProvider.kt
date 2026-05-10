package ru.smart.executor.permissions

import org.springframework.stereotype.Component
import ru.smart.permissions.condition
import ru.smart.permissions.defaultDictionaryPolicySet
import ru.smart.permissions.defaultPermissionsPolicySet
import ru.smart.permissions.entities.policy.EntityVar
import ru.smart.permissions.entities.policy.EnvironmentVar
import ru.smart.permissions.entities.policy.GlobalPolicy
import ru.smart.permissions.field
import ru.smart.permissions.fieldPolicy
import ru.smart.permissions.globalPolicy
import ru.smart.permissions.policy
import ru.smart.permissions.policySet
import ru.smart.permissions.rule
import ru.smart.permissions.usecase.GlobalPolicyProvider

@Component
class ExecutorGlobalPolicyProvider : GlobalPolicyProvider {

    override val globalPolicy: GlobalPolicy =
        globalPolicy {
            defaultPermissionsPolicySet()
            defaultDictionaryPolicySet()

            policySet("DASHBOARD") {
                policy("READ") {
                    rule {
                        condition(
                            UserEnv.groupName inside listOf(
                                "ADMIN", "USER", "DASHBOARD", "CLIENT"
                            )
                        )
                    }
                }
            }
            policySet("USER") {
                policy("READ") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                    rule {
                        condition(
                            UserEnv.groupName inside listOf(
                                "USER", "CLIENT"
                            )
                        )
                        condition(UserEnv.userUUID eq UserEnt.userUUID)
                    }
                }
                policy("CHANGE_PASSWORD_AS_ADMIN") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                }
                policy("CHANGE_PASSWORD_AS_USER") {
                    rule {
                        condition(
                            UserEnv.groupName inside listOf(
                                "USER", "CLIENT"
                            )
                        )
                        condition(UserEnv.userUUID eq UserEnt.userUUID)
                    }
                }
                policy("LIST") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                }
                policy("CREATE") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }

                }
                policy("UPDATE") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                    rule {
                        condition(UserEnv.groupName inside listOf("USER", "CLIENT"))
                        condition(UserEnv.userUUID eq UserEnt.userUUID)
                    }
                    fieldPolicy {
                        field("userEmail") {
                            rule {
                                condition(UserEnv.groupName eq "ADMIN")
                            }
                        }
                        field("groupName") {
                            rule {
                                condition(UserEnv.groupName eq "ADMIN")
                            }
                        }
                        field("fullName") {
                            rule {
                                condition(UserEnv.groupName eq "ADMIN")
                            }
                            rule {
                                condition(UserEnv.groupName inside listOf("USER", "CLIENT"))
                                condition(UserEnv.userUUID eq UserEnt.userUUID)
                            }
                        }
                    }
                }
                policy("UPDATE_BY_ADMIN") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                }
                policy("UPDATE_ITSELF") {
                    rule {
                        condition(UserEnv.groupName inside listOf("USER", "CLIENT"))
                        condition(UserEnv.userUUID eq UserEnt.userUUID)
                    }
                }
                policy("DELETE") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                }
                policy("BLOCK") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                }
                policy("RESTORE") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                }
                policy("SEARCH") {
                    rule {
                        condition(UserEnv.groupName inside listOf("ADMIN", "USER", "CLIENT"))
                    }
                }
                policy("CONTENT") {
                    rule {
                        condition(UserEnv.groupName inside listOf("ADMIN", "USER", "CLIENT"))
                    }
                }
            }

            policySet("CLIENT") {
                policy("READ") {
                    rule {
                        condition(UserEnv.groupName inside listOf("ADMIN", "DASHBOARD"))
                    }
                    rule {
                        condition(UserEnv.groupName eq "CLIENT")
                        condition(UserEnv.clientUUID eq ResourceEnt.clientUUID)
                    }
                }
                policy("UPDATE") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                    rule {
                        condition(UserEnv.groupName eq "CLIENT")
                        condition(UserEnv.clientUUID eq ResourceEnt.clientUUID)
                    }
                }
                policy("CREATE") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                    rule {
                        condition(UserEnv.groupName eq "CLIENT")
                        condition(UserEnv.clientUUID eq ResourceEnt.clientUUID)
                    }
                }
                policy("DELETE") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                    rule {
                        condition(UserEnv.groupName eq "CLIENT")
                        condition(UserEnv.clientUUID eq ResourceEnt.clientUUID)
                    }
                }
            }

            defaultPermissionsPolicySet()

            policySet("AUTH") {
                policy("AUTH_AS_USER") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                }
            }
        }

    object UserEnv {
        val userUUID = EnvironmentVar("User.userUUID")
        val groupName = EnvironmentVar("User.groupName")
        val clientUUID = EnvironmentVar("User.clientUUID")
    }

    private object UserEnt {
        val userUUID = EntityVar("User.userUUID")
    }

    private object ResourceEnt {
        val clientUUID = EntityVar("Resource.clientUUID")
    }
}
