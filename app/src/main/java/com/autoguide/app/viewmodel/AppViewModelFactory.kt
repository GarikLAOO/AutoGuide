package com.autoguide.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.autoguide.app.AutoGuideApp

class AppViewModelFactory(
    private val app: AutoGuideApp
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(app.authRepository) as T

            modelClass.isAssignableFrom(CatalogViewModel::class.java) ->
                CatalogViewModel(app.carRepository, app.authRepository) as T

            modelClass.isAssignableFrom(CarDetailViewModel::class.java) ->
                CarDetailViewModel(app.carRepository, app.authRepository) as T

            modelClass.isAssignableFrom(GarageViewModel::class.java) ->
                GarageViewModel(app.carRepository, app.authRepository) as T

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}