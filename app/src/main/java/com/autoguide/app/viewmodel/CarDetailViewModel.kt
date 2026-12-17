package com.autoguide.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.autoguide.app.data.local.entity.CarWithBrand
import com.autoguide.app.data.repository.AuthRepository
import com.autoguide.app.data.repository.CarRepository
import com.autoguide.app.util.FuelCostCalculator
import com.autoguide.app.util.FuelCostResult
import kotlinx.coroutines.launch

class CarDetailViewModel(
    private val carRepository: CarRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val currentCarId = MutableLiveData<Int>()

    val currencyCode: LiveData<String> = authRepository.currencyCode

    val car: LiveData<CarWithBrand?> = currentCarId.switchMap { id ->
        carRepository.observeCarById(id)
    }

    val isInGarage: LiveData<Boolean> = currentCarId.switchMap { id ->
        if (authRepository.isLoggedIn()) {
            carRepository.observeIsInGarage(authRepository.getCurrentUserId(), id)
        } else {
            MutableLiveData(false)
        }
    }

    private val _authRequiredEvent = MutableLiveData(false)
    val authRequiredEvent: LiveData<Boolean> = _authRequiredEvent

    fun loadCar(carId: Int) {
        if (currentCarId.value != carId) {
            currentCarId.value = carId
        }
    }

    fun toggleGarage() {
        val carId = currentCarId.value ?: return
        if (!authRepository.isLoggedIn()) {
            _authRequiredEvent.value = true
            return
        }
        val userId = authRepository.getCurrentUserId()
        val currentlySaved = isInGarage.value == true
        viewModelScope.launch {
            carRepository.toggleGarage(userId, carId, currentlySaved)
        }
    }

    fun consumeAuthRequiredEvent() {
        _authRequiredEvent.value = false
    }

    fun calculateFuelCost(
        consumptionPer100Km: Double,
        monthlyDistanceKm: Int,
        pricePerUnit: Double
    ): FuelCostResult {
        return FuelCostCalculator.calculate(
            consumptionPer100Km = consumptionPer100Km,
            monthlyDistanceKm = monthlyDistanceKm,
            pricePerUnit = pricePerUnit
        )
    }

    fun clearSessionForAuth() {
        authRepository.logout()
    }
}