package com.autoguide.app.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.autoguide.app.MainDispatcherRule
import com.autoguide.app.data.local.SessionManager
import com.autoguide.app.data.local.entity.UserEntity
import com.autoguide.app.data.repository.AuthRepository
import com.autoguide.app.data.repository.AuthResult
import com.autoguide.app.data.repository.CarRepository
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
class GarageViewModelTest {

    @get:Rule
    val instantTaskRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var carRepository: CarRepository
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: GarageViewModel

    private val validUserId = SessionManager.NO_USER + 10

    @Before
    fun setUp() {
        carRepository = mockk(relaxed = true)
        authRepository = mockk(relaxed = true)
        every { authRepository.getCurrentUserId() } returns validUserId
        every { authRepository.getCurrentUserName() } returns "Олександр"
        every { authRepository.isLoggedIn() } returns true
        every { authRepository.currencyCode } returns MutableLiveData("USD")

        viewModel = GarageViewModel(carRepository, authRepository)
    }

    @Test
    fun `updateProfile success updates userName and sets confirmation message`() = runTest {
        val updatedUser = mockk<UserEntity>(relaxed = true)
        every { updatedUser.name } returns "Ігор"
        coEvery {
            authRepository.updateProfile("Ігор", "igor@autoguide.ua", "")
        } returns AuthResult.Success(updatedUser)

        viewModel.updateProfile("Ігор", "igor@autoguide.ua", "")

        assertEquals("Ігор", viewModel.userName.value)
        assertEquals(updatedUser, viewModel.currentUser.value)
        assertEquals("Дані профілю успішно оновлено", viewModel.profileUpdateMessage.value)
    }

    @Test
    fun `updateProfile failure publishes error message without changing userName`() = runTest {
        coEvery {
            authRepository.updateProfile("І", "bad", "")
        } returns AuthResult.Error("Ім'я має містити щонайменше 2 символи")

        viewModel.updateProfile("І", "bad", "")

        assertEquals("Олександр", viewModel.userName.value)
        assertEquals("Ім'я має містити щонайменше 2 символи", viewModel.profileUpdateMessage.value)
    }

    @Test
    fun `removeFromGarage ignores call when no user is logged in`() = runTest {
        every { authRepository.getCurrentUserId() } returns SessionManager.NO_USER

        viewModel.removeFromGarage(carId = 3)

        coVerify(exactly = 0) { carRepository.removeFromGarage(any(), any()) }
    }

    @Test
    fun `removeFromGarage removes car for logged-in user`() = runTest {
        viewModel.removeFromGarage(carId = 3)

        coVerify(exactly = 1) { carRepository.removeFromGarage(validUserId, 3) }
    }

    @Test
    fun `updateNote delegates note and status update to repository`() = runTest {
        viewModel.updateNote(itemId = 7L, note = "Записатися на суботу", status = "На тест-драйв")

        coVerify(exactly = 1) {
            carRepository.updateGarageNote(7L, "Записатися на суботу", "На тест-драйв")
        }
    }

    @Test
    fun `logout clears session via authRepository`() {
        viewModel.logout()

        verify(exactly = 1) { authRepository.logout() }
    }
}