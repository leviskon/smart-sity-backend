package ru.smart.permissions.usecase

import org.junit.Assert
import org.junit.Before
import org.junit.Test
import ru.smart.permissions.TestPolicyProvider

class GetPolicyUseCaseTest {
    private lateinit var getPolicyUseCase: GetPolicyUseCase

    @Before
    fun setUp() {
        getPolicyUseCase = GetPolicyUseCase(TestPolicyProvider)
    }

    @Test
    fun `get declared policy`() {
        val policy = getPolicyUseCase.execute("USER", "READ")
        Assert.assertNotNull(policy)
        println(policy)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `get undeclared policy`() {
        getPolicyUseCase.execute("TEST1", "TEST2")
    }
}
