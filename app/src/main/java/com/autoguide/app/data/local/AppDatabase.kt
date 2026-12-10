package com.autoguide.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.autoguide.app.data.local.dao.CarDao
import com.autoguide.app.data.local.dao.GarageDao
import com.autoguide.app.data.local.dao.UserDao
import com.autoguide.app.data.local.entity.BrandEntity
import com.autoguide.app.data.local.entity.CarEntity
import com.autoguide.app.data.local.entity.GarageItemEntity
import com.autoguide.app.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        BrandEntity::class,
        CarEntity::class,
        GarageItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun carDao(): CarDao
    abstract fun garageDao(): GarageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "autoguide_database"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}