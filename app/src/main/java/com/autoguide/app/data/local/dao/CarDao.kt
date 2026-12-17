package com.autoguide.app.data.local.dao

import androidx.lifecycle.LiveData
import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.autoguide.app.data.local.entity.BrandEntity
import com.autoguide.app.data.local.entity.CarEntity
import com.autoguide.app.data.local.entity.CarWithBrand

@Dao
interface CarDao {

    @Upsert
    suspend fun insertBrands(brands: List<BrandEntity>)

    @Upsert
    suspend fun insertCars(cars: List<CarEntity>)

    @Transaction
    @Query(
        """
        SELECT cars.* FROM cars
        INNER JOIN brands ON cars.brand_id = brands.id
        WHERE (:query = ''
            OR cars.model LIKE '%' || :query || '%'
            OR brands.name LIKE '%' || :query || '%'
            OR cars.body_type LIKE '%' || :query || '%')
        AND (:fuelType = '' OR cars.fuel_type = :fuelType)
        ORDER BY cars.id ASC
        """
    )
    fun getCarsPagingSource(query: String, fuelType: String): PagingSource<Int, CarWithBrand>

    @Transaction
    @Query("SELECT * FROM cars WHERE id = :carId LIMIT 1")
    fun observeCarById(carId: Int): LiveData<CarWithBrand?>

    @Transaction
    @Query("SELECT * FROM cars WHERE id = :carId LIMIT 1")
    suspend fun getCarById(carId: Int): CarWithBrand?

    @Query("SELECT COUNT(*) FROM cars")
    suspend fun getCarsCount(): Int

    @Query("SELECT id FROM cars")
    suspend fun getAllCarIds(): List<Int>
}