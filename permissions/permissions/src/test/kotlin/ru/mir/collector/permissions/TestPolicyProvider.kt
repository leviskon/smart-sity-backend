package ru.smart.permissions

import ru.smart.permissions.entities.policy.EntityVar
import ru.smart.permissions.entities.policy.EnvironmentVar
import ru.smart.permissions.entities.policy.GlobalPolicy
import ru.smart.permissions.usecase.GlobalPolicyProvider

object TestPolicyProvider : GlobalPolicyProvider {

    override val globalPolicy: GlobalPolicy =
        globalPolicy {
            policySet("USER") {
                policy("READ") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
                    }
                    rule {
                        condition(
                            UserEnv.groupName inside listOf(
                                "USER"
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
                        condition(UserEnv.groupName inside listOf("USER"))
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
                        condition(UserEnv.groupName inside listOf("USER"))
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
                                condition(UserEnv.groupName inside listOf("USER"))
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
                        condition(UserEnv.groupName inside listOf("USER"))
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
                policy("SEARCH_BY_FULLNAME") {
                    rule {
                        condition(UserEnv.groupName inside listOf("USER"))
                    }
                }
                policy("ROOT_UPDATE") {
                    rule {
                        condition(UserEnv.groupName eq "ADMIN")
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
                        }
                    }
                }
            }
        }

    private object UserEnv {
        val userUUID = EnvironmentVar("User.userUUID")
        val groupName = EnvironmentVar("User.groupName")
    }

    private object UserEnt {
        val userUUID = EntityVar("User.userUUID")
    }

}
