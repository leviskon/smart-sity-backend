package ru.smart.permissions.usecase

import org.junit.Before
import org.junit.Test
import ru.smart.permissions.TestPolicyProvider
import ru.smart.permissions.entities.PermissionDeniedException
import ru.smart.permissions.entities.context.PermissionObject
import ru.smart.permissions.entities.context.FieldWithValue
import ru.smart.permissions.entities.context.PermissionContext
import java.util.UUID

class AssertPermissionUseCaseTest {
    private lateinit var assertPermissionUseCase: AssertPermissionUseCase

    @Before
    fun setUp() {
        val getPolicyUseCase = GetPolicyUseCase(TestPolicyProvider)
        val checkPermissionUseCase = CheckPermissionUseCase(getPolicyUseCase)

        assertPermissionUseCase = AssertPermissionUseCase(
            checkPermissionUseCase = checkPermissionUseCase
        )
    }

    @Test
    fun `admin can read user`() {
        val context = PermissionContext(
            entityPermissionObject = PermissionObject.Entity(
                name = "User"
            ),
            environmentPermissionObject = PermissionObject.Environment(
                name = "User",
                field = FieldWithValue("groupName", "ADMIN")
            )
        )

        assertPermissionUseCase.execute(
            entity = "USER",
            action = "READ",
            context = context
        )
    }

    @Test(expected = PermissionDeniedException::class)
    fun `user could not read other user info`() {
        val context = PermissionContext(
            entityPermissionObject = PermissionObject.Entity(
                name = "User",
                fields = listOf(
                    FieldWithValue("groupName", "SOME_USER"),
                    FieldWithValue("userUUID", UUID.randomUUID().toString())
                )
            ),
            environmentPermissionObject = PermissionObject.Environment(
                name = "User",
                fields = listOf(
                    FieldWithValue("groupName", "SOME_USER"),
                    FieldWithValue("userUUID", UUID.randomUUID().toString())
                )
            )
        )

        assertPermissionUseCase.execute(
            entity = "USER",
            action = "READ",
            context = context
        )
    }

    @Test
    fun `user can change password`() {
        val uuid = UUID.randomUUID().toString()

        val context = PermissionContext(
            entityPermissionObject = PermissionObject.Entity(
                name = "User",
                field = FieldWithValue("userUUID", uuid)
            ),
            environmentPermissionObject = PermissionObject.Environment(
                name = "User",
                fields = listOf(
                    FieldWithValue("groupName", "USER"),
                    FieldWithValue("userUUID", uuid)
                )
            )
        )

        assertPermissionUseCase.execute(
            entity = "USER",
            action = "CHANGE_PASSWORD_AS_USER",
            context = context
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `request undeclared permission`() {
        val context = PermissionContext(
            entityPermissionObject = PermissionObject.Entity.empty,
            environmentPermissionObject = PermissionObject.Environment(
                name = "User"
            )
        )

        assertPermissionUseCase.execute(
            entity = "USER",
            action = "not declared action",
            context = context
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `no info for User-role environment`() {
        val context = PermissionContext(
            entityPermissionObject = PermissionObject.Entity.empty,
            environmentPermissionObject = PermissionObject.Environment(
                name = "User",
                field = FieldWithValue("userName", "Ivan")
            )
        )

        assertPermissionUseCase.execute(
            entity = "USER",
            action = "READ",
            context = context
        )
    }

    /*
    @Test(expected = PermissionDeniedException::class)
    fun `user could not update self email`() {
        val uuid = UUID.randomUUID().toString()
        val context = PermissionContext(
            entityPermissionObject = PermissionObject.Entity(
                name = "User",
                fields = listOf(
                    FieldWithValue("userUUID", uuid),
                    FieldWithValue("userEmail", "new-email@gmail.com")
                )
            ),

            environmentPermissionObject = PermissionObject.Environment(
                name = "User",
                fields = listOf(
                    FieldWithValue("userUUID", uuid),
                    FieldWithValue("groupName", "USER")
                )
            )
        )

        assertPermissionUseCase.execute(
            entity = "USER",
            action = "UPDATE",
            context = context
        )
    }*/

}
