package com.autoguide.app.util

object InputValidator {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateRegistration(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): String? {
        if (name.trim().length < 2) {
            return "Ім'я має містити щонайменше 2 символи"
        }
        if (!isValidEmail(email)) {
            return "Введіть коректну адресу електронної пошти"
        }
        if (password.length < 6) {
            return "Пароль має містити щонайменше 6 символів"
        }
        if (password != confirmPassword) {
            return "Паролі не співпадають"
        }
        return null
    }

    fun validateLogin(email: String, password: String): String? {
        if (!isValidEmail(email)) {
            return "Введіть коректну адресу електронної пошти"
        }
        if (password.isBlank()) {
            return "Введіть пароль"
        }
        return null
    }

    fun validateProfileUpdate(
        name: String,
        email: String,
        newPassword: String
    ): String? {
        if (name.trim().length < 2) {
            return "Ім'я має містити щонайменше 2 символи"
        }
        if (!isValidEmail(email)) {
            return "Введіть коректну адресу електронної пошти"
        }
        if (newPassword.isNotEmpty() && newPassword.length < 6) {
            return "Новий пароль має містити щонайменше 6 символів"
        }
        return null
    }

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())
}