package ru.smart.permissions.usecase

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ru.smart.permissions.TestPolicyProvider
import ru.smart.permissions.entities.PermissionDeniedException
import ru.smart.permissions.entities.context.PermissionObject
import ru.smart.permissions.entities.context.FieldWithValue
import ru.smart.permissions.entities.context.PermissionContext
import java.util.UUID

class GetProhibitedFieldsForActionUseCaseTest {
    private lateinit var getProhibitedFieldsForActionUseCase: GetProhibitedFieldsForActionUseCase

    @Before
    fun setUp() {
        val getPolicyUseCase = GetPolicyUseCase(TestPolicyProvider)
        val checkPermissionUseCase = CheckPermissionUseCase(getPolicyUseCase)
        val assertPermissionUseCase = AssertPermissionUseCase(checkPermissionUseCase)

        getProhibitedFieldsForActionUseCase = GetProhibitedFieldsForActionUseCase(
            getPolicyUseCase = getPolicyUseCase,
            assertPermissionUseCase = assertPermissionUseCase
        )
    }

    @Test
    fun `get fields for entity USER action UPDATE role ADMIN`() {
        val context = PermissionContext(
            environmentPermissionObject = PermissionObject.Environment("User", FieldWithValue("groupName", "ADMIN"))
        )

        val fields = getProhibitedFieldsForActionUseCase.execute(
            entity = "USER",
            action = "UPDATE",
            context = context
        )

        val expected = emptyList<String>()

        assertEquals(expected, fields)
    }

    @Test
    fun `get fields for entity USER action UPDATE role USER`() {
        val uuid = UUID.randomUUID().toString()

        val context = PermissionContext(
            entityPermissionObject = PermissionObject.Entity(
                name = "User",
                field = FieldWithValue("userUUID", uuid)
            ),
            environmentPermissionObject = PermissionObject.Environment(
                "User",
                fields = listOf(
                    FieldWithValue("groupName", "USER"),
                    FieldWithValue("userUUID", uuid)
                )
            )
        )

        val fields = getProhibitedFieldsForActionUseCase.execute(
            entity = "USER",
            action = "UPDATE",
            context = context
        )

        val expected = listOf(
            "userEmail",
            "groupName"
        )

        assertEquals(expected, fields)
    }

    @Test(expected = PermissionDeniedException::class)
    fun `get fields for entity USER action ROOT_UPDATE role USER`() {
        val context = PermissionContext(
            environmentPermissionObject = PermissionObject.Environment(
                "User",
                fields = listOf(
                    FieldWithValue("groupName", "USER"),
                    FieldWithValue("userUUID", UUID.randomUUID().toString())
                )
            )
        )

        getProhibitedFieldsForActionUseCase.execute(
            entity = "USER",
            action = "ROOT_UPDATE",
            context = context
        )
    }

}
