package com.autoguide.app

import android.app.Application
import com.autoguide.app.data.local.AppDatabase
import com.autoguide.app.data.local.SessionManager
import com.autoguide.app.data.remote.RetrofitClient
import com.autoguide.app.data.repository.AuthRepository
import com.autoguide.app.data.repository.CarRepository
import androidx.appcompat.app.AppCompatDelegate
class AutoGuideApp : Application() {

    override fun onCreate() {
        super.onCreate()
        val nightMode = when (sessionManager.getThemeMode()) {
            SessionManager.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            SessionManager.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val sessionManager: SessionManager by lazy { SessionManager(this) }

    val authRepository: AuthRepository by lazy {
        AuthRepository(database.userDao(), sessionManager)
    }

    val carRepository: CarRepository by lazy {
        CarRepository(database.carDao(), database.garageDao(), RetrofitClient.apiService)
    }
}