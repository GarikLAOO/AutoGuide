package com.autoguide.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.autoguide.app.data.local.SessionManager
import com.autoguide.app.data.local.entity.GarageCarWithDetails
import com.autoguide.app.data.local.entity.UserEntity
import com.autoguide.app.data.repository.AuthRepository
import com.autoguide.app.data.repository.AuthResult
import com.autoguide.app.data.repository.CarRepository
import kotlinx.coroutines.launch

class GarageViewModel(
    private val carRepository: CarRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val currentUserId = MutableLiveData(authRepository.getCurrentUserId())

    private val _userName = MutableLiveData(authRepository.getCurrentUserName())
    val userName: LiveData<String> = _userName

    private val _currentUser = MutableLiveData<UserEntity?>(null)
    val currentUser: LiveData<UserEntity?> = _currentUser

    private val _isLoggedIn = MutableLiveData(authRepository.isLoggedIn())
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn

    private val _profileUpdateMessage = MutableLiveData<String?>(null)
    val profileUpdateMessage: LiveData<String?> = _profileUpdateMessage

    val currencyCode: LiveData<String> = authRepository.currencyCode

    fun getCurrencyCode(): String = authRepository.getCurrencyCode()

    fun saveCurrencyCode(code: String) {
        authRepository.saveCurrencyCode(code)
    }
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

        viewModelScope.launch {
            _currentUser.value = authRepository.getCurrentUser()
        }
    }

    fun getThemeMode(): Int = authRepository.getThemeMode()

    fun saveThemeMode(mode: Int) {
        authRepository.saveThemeMode(mode)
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

    fun updateProfile(name: String, email: String, newPassword: String) {
        viewModelScope.launch {
            when (val result = authRepository.updateProfile(name, email, newPassword)) {
                is AuthResult.Success -> {
                    _currentUser.value = result.user
                    _userName.value = result.user.name
                    _profileUpdateMessage.value = "Дані профілю успішно оновлено"
                }
                is AuthResult.Error -> {
                    _profileUpdateMessage.value = result.message
                }
            }
        }
    }

    fun isNotificationsEnabled(): Boolean = authRepository.isNotificationsEnabled()
    fun setNotificationsEnabled(enabled: Boolean) = authRepository.setNotificationsEnabled(enabled)

    fun isAutoSyncWifiEnabled(): Boolean = authRepository.isAutoSyncWifiEnabled()
    fun setAutoSyncWifiEnabled(enabled: Boolean) = authRepository.setAutoSyncWifiEnabled(enabled)

    fun clearProfileUpdateMessage() {
        _profileUpdateMessage.value = null
    }

    fun logout() {
        authRepository.logout()
        refreshSession()
    }
}