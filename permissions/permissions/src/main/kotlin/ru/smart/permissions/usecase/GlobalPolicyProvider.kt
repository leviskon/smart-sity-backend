package ru.smart.permissions.usecase

import ru.smart.permissions.entities.policy.GlobalPolicy

interface GlobalPolicyProvider {

     val globalPolicy: GlobalPolicy
}
