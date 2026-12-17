package com.autoguide.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.autoguide.app.data.local.entity.CarWithBrand
import com.autoguide.app.data.remote.RetrofitClient
import com.autoguide.app.data.repository.AuthRepository
import com.autoguide.app.data.repository.CarRepository
import kotlinx.coroutines.launch

data class CatalogFilter(
    val query: String = "",
    val fuelType: String = ""
)

class CatalogViewModel(
    private val carRepository: CarRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val currencyCode: LiveData<String> = authRepository.currencyCode

    private val searchQuery = MutableLiveData("")
    private val selectedFuel = MutableLiveData("")

    private val activeFilter = MediatorLiveData<CatalogFilter>().apply {
        value = CatalogFilter()
        addSource(searchQuery) { query ->
            value = (value ?: CatalogFilter()).copy(query = query)
        }
        addSource(selectedFuel) { fuel ->
            value = (value ?: CatalogFilter()).copy(fuelType = fuel)
        }
    }

    val cars: LiveData<PagingData<CarWithBrand>> = activeFilter.switchMap { filter ->
        carRepository.getCarsPager(filter.query, filter.fuelType).cachedIn(viewModelScope)
    }

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    private val _isEmptyOffline = MutableLiveData(false)
    val isEmptyOffline: LiveData<Boolean> = _isEmptyOffline

    private val _isServerAvailable = MutableLiveData<Boolean?>(null)
    val isServerAvailable: LiveData<Boolean?> = _isServerAvailable

    fun loadInitialCatalog() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            val result = carRepository.ensureCatalogLoaded()
            val hasCache = carRepository.hasCachedCars()
            _isRefreshing.value = false

            if (result.isFailure) {
                _isEmptyOffline.value = !hasCache
                _errorMessage.value = if (hasCache) {
                    "Немає підключення до мережі. Показано збережені дані."
                } else {
                    "Не вдалося завантажити каталог. Перевірте інтернет."
                }
            } else {
                _isEmptyOffline.value = false
            }
        }
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            val result = carRepository.refreshCatalog()
            val hasCache = carRepository.hasCachedCars()
            _isRefreshing.value = false

            if (result.isFailure) {
                _isEmptyOffline.value = !hasCache
                _errorMessage.value = "Помилка оновлення каталогу. Перевірте підключення."
            } else {
                _isEmptyOffline.value = false
            }
        }
    }


    fun setSearchQuery(query: String) {
        if (searchQuery.value != query) {
            searchQuery.value = query
        }
    }

    fun setFuelFilter(fuelType: String) {
        if (selectedFuel.value != fuelType) {
            selectedFuel.value = fuelType
        }
    }

    fun resetFilters() {
        searchQuery.value = ""
        selectedFuel.value = ""
    }

    fun clearError() {
        _errorMessage.value = null
    }
}