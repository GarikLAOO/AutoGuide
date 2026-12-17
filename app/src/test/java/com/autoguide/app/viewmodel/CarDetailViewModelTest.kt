package com.autoguide.app.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.autoguide.app.MainDispatcherRule
import com.autoguide.app.data.local.SessionManager
import com.autoguide.app.data.repository.AuthRepository
import com.autoguide.app.data.repository.CarRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CarDetailViewModelTest {

    @get:Rule
    val instantTaskRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var carRepository: CarRepository
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: CarDetailViewModel

    @Before
    fun setUp() {
        carRepository = mockk(relaxed = true)
        authRepository = mockk(relaxed = true)
        every { authRepository.currencyCode } returns MutableLiveData("USD")
        viewModel = CarDetailViewModel(carRepository, authRepository)
    }

    @Test
    fun `toggleGarage triggers authRequiredEvent for guest and does not touch repository`() = runTest {
        every { authRepository.isLoggedIn() } returns false
        viewModel.loadCar(5)

        viewModel.toggleGarage()

        assertTrue(viewModel.authRequiredEvent.value == true)
        coVerify(exactly = 0) { carRepository.toggleGarage(any(), any(), any()) }
    }

    @Test
    fun `toggleGarage calls repository for authenticated user`() = runTest {
        val validUserId = SessionManager.NO_USER + 10
        every { authRepository.isLoggedIn() } returns true
        every { authRepository.getCurrentUserId() } returns validUserId
        every { carRepository.observeIsInGarage(validUserId, 5) } returns MutableLiveData(false)

        viewModel.loadCar(5)
        viewModel.isInGarage.observeForever {}

        viewModel.toggleGarage()

        assertFalse(viewModel.authRequiredEvent.value == true)
        coVerify(exactly = 1) { carRepository.toggleGarage(validUserId, 5, false) }
    }

    @Test
    fun `clearSessionForAuth logs out current guest session`() {
        viewModel.clearSessionForAuth()
        verify(exactly = 1) { authRepository.logout() }
    }

    @Test
    fun `consumeAuthRequiredEvent resets flag to false`() {
        every { authRepository.isLoggedIn() } returns false
        viewModel.loadCar(1)
        viewModel.toggleGarage()
        viewModel.consumeAuthRequiredEvent()

        assertEquals(false, viewModel.authRequiredEvent.value)
    }
}