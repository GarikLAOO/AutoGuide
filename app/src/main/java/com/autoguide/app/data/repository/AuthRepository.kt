package com.autoguide.app.data.repository

import androidx.lifecycle.LiveData
import com.autoguide.app.data.local.SessionManager
import com.autoguide.app.data.local.dao.UserDao
import com.autoguide.app.data.local.entity.UserEntity
import com.autoguide.app.util.InputValidator
import com.autoguide.app.util.PasswordHasher

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class AuthRepository(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {

    val currencyCode: LiveData<String> = sessionManager.currencyCode

    fun getCurrencyCode(): String = sessionManager.getCurrencyCode()

    fun saveCurrencyCode(code: String) {
        sessionManager.saveCurrencyCode(code)
    }
    suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): AuthResult {
        val validationError = InputValidator.validateRegistration(
            name = name,
            email = email,
            password = password,
            confirmPassword = confirmPassword
        )
        if (validationError != null) {
            return AuthResult.Error(validationError)
        }

        val normalizedEmail = email.trim().lowercase()
        val existingUser = userDao.getUserByEmail(normalizedEmail)
        if (existingUser != null) {
            return AuthResult.Error("Користувач із таким email вже зареєстрований")
        }

        val user = UserEntity(
            name = name.trim(),
            email = normalizedEmail,
            passwordHash = PasswordHasher.hash(password)
        )
        val newId = userDao.insertUser(user)
        val savedUser = user.copy(id = newId)
        sessionManager.saveUserSession(savedUser.id, savedUser.name)
        return AuthResult.Success(savedUser)
    }

    suspend fun login(email: String, password: String): AuthResult {
        val validationError = InputValidator.validateLogin(email, password)
        if (validationError != null) {
            return AuthResult.Error(validationError)
        }

        val normalizedEmail = email.trim().lowercase()
        val user = userDao.getUserByEmail(normalizedEmail)
            ?: return AuthResult.Error("Невірний email або пароль")

        if (!PasswordHasher.verify(password, user.passwordHash)) {
            return AuthResult.Error("Невірний email або пароль")
        }

        sessionManager.saveUserSession(user.id, user.name)
        return AuthResult.Success(user)
    }

    suspend fun updateProfile(
        name: String,
        email: String,
        newPassword: String
    ): AuthResult {
        val currentUser = getCurrentUser()
            ?: return AuthResult.Error("Користувача не знайдено. Увійдіть повторно.")

        val validationError = InputValidator.validateProfileUpdate(name, email, newPassword)
        if (validationError != null) {
            return AuthResult.Error(validationError)
        }

        val normalizedEmail = email.trim().lowercase()
        val existingByEmail = userDao.getUserByEmail(normalizedEmail)
        if (existingByEmail != null && existingByEmail.id != currentUser.id) {
            return AuthResult.Error("Цей email вже використовується іншим акаунтом")
        }

        val updatedPasswordHash = if (newPassword.isNotEmpty()) {
            PasswordHasher.hash(newPassword)
        } else {
            currentUser.passwordHash
        }

        val updatedUser = currentUser.copy(
            name = name.trim(),
            email = normalizedEmail,
            passwordHash = updatedPasswordHash
        )

        userDao.updateUser(updatedUser)
        sessionManager.saveUserSession(updatedUser.id, updatedUser.name)
        return AuthResult.Success(updatedUser)
    }

    fun continueAsGuest() {
        sessionManager.startGuestSession()
    }

    fun logout() {
        sessionManager.clearSession()
    }

    suspend fun getCurrentUser(): UserEntity? {
        val userId = sessionManager.getCurrentUserId()
        if (userId == SessionManager.NO_USER) return null
        return userDao.getUserById(userId)
    }

    fun getThemeMode(): Int = sessionManager.getThemeMode()

    fun saveThemeMode(mode: Int) {
        sessionManager.saveThemeMode(mode)
    }

    fun isNotificationsEnabled(): Boolean = sessionManager.isNotificationsEnabled()
    fun setNotificationsEnabled(enabled: Boolean) = sessionManager.setNotificationsEnabled(enabled)

    fun isAutoSyncWifiEnabled(): Boolean = sessionManager.isAutoSyncWifiEnabled()
    fun setAutoSyncWifiEnabled(enabled: Boolean) = sessionManager.setAutoSyncWifiEnabled(enabled)

    fun getCurrentUserId(): Long = sessionManager.getCurrentUserId()
    fun getCurrentUserName(): String = sessionManager.getCurrentUserName()
    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()
    fun hasActiveSession(): Boolean = sessionManager.hasActiveSession()
}