package com.autoguide.app.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.autoguide.app.data.local.entity.GarageCarWithDetails
import com.autoguide.app.data.local.entity.GarageItemEntity

@Dao
interface GarageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToGarage(item: GarageItemEntity): Long

    @Query("DELETE FROM garage_items WHERE user_id = :userId AND car_id = :carId")
    suspend fun removeFromGarage(userId: Long, carId: Int)

    @Query("UPDATE garage_items SET note = :note, status = :status WHERE id = :itemId")
    suspend fun updateNoteAndStatus(itemId: Long, note: String, status: String)

    @Transaction
    @Query("SELECT * FROM garage_items WHERE user_id = :userId ORDER BY added_at DESC")
    fun observeGarage(userId: Long): LiveData<List<GarageCarWithDetails>>

    @Query("SELECT EXISTS(SELECT 1 FROM garage_items WHERE user_id = :userId AND car_id = :carId)")
    fun observeIsInGarage(userId: Long, carId: Int): LiveData<Boolean>

    @Query("SELECT COUNT(*) FROM garage_items WHERE user_id = :userId")
    fun observeGarageCount(userId: Long): LiveData<Int>
}