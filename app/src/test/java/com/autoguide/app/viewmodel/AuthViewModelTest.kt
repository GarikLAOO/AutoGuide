package com.autoguide.app.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.autoguide.app.MainDispatcherRule
import com.autoguide.app.data.local.entity.UserEntity
import com.autoguide.app.data.repository.AuthRepository
import com.autoguide.app.data.repository.AuthResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val instantTaskRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        authRepository = mockk(relaxed = true)
        viewModel = AuthViewModel(authRepository)
    }

    @Test
    fun `login with valid credentials sets Authenticated state`() = runTest {
        val mockUser = mockk<UserEntity>(relaxed = true)
        coEvery { authRepository.login("user@test.ua", "123456") } returns AuthResult.Success(mockUser)

        viewModel.login("user@test.ua", "123456")

        assertEquals(AuthUiState.Authenticated, viewModel.uiState.value)
        coVerify(exactly = 1) { authRepository.login("user@test.ua", "123456") }
    }

    @Test
    fun `login with invalid credentials sets Error state with message`() = runTest {
        coEvery {
            authRepository.login("user@test.ua", "wrong")
        } returns AuthResult.Error("Невірний email або пароль")

        viewModel.login("user@test.ua", "wrong")

        assertEquals(AuthUiState.Error("Невірний email або пароль"), viewModel.uiState.value)
    }

    @Test
    fun `register success sets Authenticated state`() = runTest {
        val mockUser = mockk<UserEntity>(relaxed = true)
        coEvery {
            authRepository.register("Ігор", "igor@test.ua", "123456", "123456")
        } returns AuthResult.Success(mockUser)

        viewModel.register("Ігор", "igor@test.ua", "123456", "123456")

        assertEquals(AuthUiState.Authenticated, viewModel.uiState.value)
    }

    @Test
    fun `continueAsGuest activates guest mode and sets Authenticated state`() {
        viewModel.continueAsGuest()

        verify(exactly = 1) { authRepository.continueAsGuest() }
        assertEquals(AuthUiState.Authenticated, viewModel.uiState.value)
    }

    @Test
    fun `resetState returns uiState back to Idle`() {
        every { authRepository.hasActiveSession() } returns false
        viewModel.continueAsGuest()
        viewModel.resetState()

        assertEquals(AuthUiState.Idle, viewModel.uiState.value)
    }
}