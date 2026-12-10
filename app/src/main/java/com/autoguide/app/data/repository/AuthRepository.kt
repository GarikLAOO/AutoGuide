package com.autoguide.app.data.repository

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

    fun continueAsGuest() {
        sessionManager.startGuestSession()
    }

    fun logout() {
        sessionManager.clearSession()
    }

    fun getCurrentUserId(): Long = sessionManager.getCurrentUserId()
    fun getCurrentUserName(): String = sessionManager.getCurrentUserName()
    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()
    fun hasActiveSession(): Boolean = sessionManager.hasActiveSession()
}