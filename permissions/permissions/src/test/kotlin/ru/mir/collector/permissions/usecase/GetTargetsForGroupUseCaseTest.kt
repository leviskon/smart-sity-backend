package ru.smart.permissions.usecase

import org.junit.Assert
import org.junit.Before
import org.junit.Test

import ru.smart.permissions.TestPolicyProvider

class GetTargetsForGroupUseCaseTest {
    private lateinit var getTargetsForGroupUseCase: GetTargetsForGroupUseCase

    @Before
    fun setUp() {
        getTargetsForGroupUseCase = GetTargetsForGroupUseCase(TestPolicyProvider)
    }

    @Test
    fun `get targets for user`() {
        val targets = getTargetsForGroupUseCase.execute("USER")

        val expected = listOf(
            "USER.CHANGE_PASSWORD_AS_USER",
            "USER.READ",
            "USER.SEARCH_BY_FULLNAME",
            "USER.UPDATE",
            "USER.UPDATE_ITSELF"
        )

        Assert.assertEquals(expected, targets)
    }

    @Test
    fun `get empty targets for undeclared group`() {
        val targets = getTargetsForGroupUseCase.execute("TEST1")

        Assert.assertTrue(targets.isEmpty())
    }
}
