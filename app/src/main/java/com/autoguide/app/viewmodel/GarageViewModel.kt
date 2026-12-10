package com.autoguide.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.autoguide.app.data.local.SessionManager
import com.autoguide.app.data.local.entity.GarageCarWithDetails
import com.autoguide.app.data.repository.AuthRepository
import com.autoguide.app.data.repository.CarRepository
import kotlinx.coroutines.launch

class GarageViewModel(
    private val carRepository: CarRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val currentUserId = MutableLiveData(authRepository.getCurrentUserId())

    private val _userName = MutableLiveData(authRepository.getCurrentUserName())
    val userName: LiveData<String> = _userName

    private val _isLoggedIn = MutableLiveData(authRepository.isLoggedIn())
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn

    val garageItems: LiveData<List<GarageCarWithDetails>> = currentUserId.switchMap { userId ->
        if (userId != SessionManager.NO_USER) {
            carRepository.observeGarage(userId)
        } else {
            MutableLiveData(emptyList())
        }
    }

    val garageCount: LiveData<Int> = currentUserId.switchMap { userId ->
        if (userId != SessionManager.NO_USER) {
            carRepository.observeGarageCount(userId)
        } else {
            MutableLiveData(0)
        }
    }

    fun refreshSession() {
        currentUserId.value = authRepository.getCurrentUserId()
        _userName.value = authRepository.getCurrentUserName()
        _isLoggedIn.value = authRepository.isLoggedIn()
    }

    fun updateNote(itemId: Long, note: String, status: String) {
        viewModelScope.launch {
            carRepository.updateGarageNote(itemId, note, status)
        }
    }

    fun removeFromGarage(carId: Int) {
        val userId = authRepository.getCurrentUserId()
        if (userId == SessionManager.NO_USER) return
        viewModelScope.launch {
            carRepository.removeFromGarage(userId, carId)
        }
    }

    fun logout() {
        authRepository.logout()
        refreshSession()
    }
}