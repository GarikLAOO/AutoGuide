package com.autoguide.app.data.repository

import androidx.lifecycle.LiveData
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.liveData
import com.autoguide.app.data.local.dao.CarDao
import com.autoguide.app.data.local.dao.GarageDao
import com.autoguide.app.data.local.entity.CarWithBrand
import com.autoguide.app.data.local.entity.GarageCarWithDetails
import com.autoguide.app.data.local.entity.GarageItemEntity
import com.autoguide.app.data.remote.CarApiService
import com.autoguide.app.data.remote.toEntity

class CarRepository(
    private val carDao: CarDao,
    private val garageDao: GarageDao,
    private val apiService: CarApiService
) {

    fun getCarsPager(query: String, fuelType: String): LiveData<PagingData<CarWithBrand>> {
        return Pager(
            config = PagingConfig(
                pageSize = 5,
                prefetchDistance = 2,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                carDao.getCarsPagingSource(query.trim(), fuelType)
            }
        ).liveData
    }

    suspend fun ensureCatalogLoaded(): Result<Unit> {
        return if (carDao.getCarsCount() == 0) {
            refreshCatalog()
        } else {
            Result.success(Unit)
        }
    }

    suspend fun refreshCatalog(): Result<Unit> {
        return try {
            val response = apiService.getCatalog()
            carDao.insertBrands(response.brands.map { it.toEntity() })
            carDao.insertCars(response.cars.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun hasCachedCars(): Boolean = carDao.getCarsCount() > 0

    fun observeCarById(carId: Int): LiveData<CarWithBrand?> = carDao.observeCarById(carId)

    fun observeGarage(userId: Long): LiveData<List<GarageCarWithDetails>> =
        garageDao.observeGarage(userId)

    fun observeIsInGarage(userId: Long, carId: Int): LiveData<Boolean> =
        garageDao.observeIsInGarage(userId, carId)

    fun observeGarageCount(userId: Long): LiveData<Int> =
        garageDao.observeGarageCount(userId)

    suspend fun toggleGarage(userId: Long, carId: Int, isCurrentlyInGarage: Boolean) {
        if (isCurrentlyInGarage) {
            garageDao.removeFromGarage(userId, carId)
        } else {
            garageDao.addToGarage(
                GarageItemEntity(
                    userId = userId,
                    carId = carId
                )
            )
        }
    }

    /**
     * Синхронізує каталог із сервером і повертає кількість справді нових моделей,
     * яких раніше не було в локальній базі Room.
     */
    suspend fun syncCatalogAndCountNew(): Result<Int> {
        return try {
            val existingIds = carDao.getAllCarIds().toSet()
            val response = apiService.getCatalog()

            val newCarsCount = if (existingIds.isEmpty()) {
                0 // Перше наповнення порожньої БД не вважаємо "новинками"
            } else {
                response.cars.count { it.id !in existingIds }
            }

            carDao.insertBrands(response.brands.map { it.toEntity() })
            carDao.insertCars(response.cars.map { it.toEntity() })
            Result.success(newCarsCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateGarageNote(itemId: Long, note: String, status: String) {
        garageDao.updateNoteAndStatus(itemId, note.trim(), status)
    }

    suspend fun removeFromGarage(userId: Long, carId: Int) {
        garageDao.removeFromGarage(userId, carId)
    }
}