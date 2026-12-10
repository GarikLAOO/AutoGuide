package com.autoguide.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cars",
    foreignKeys = [
        ForeignKey(
            entity = BrandEntity::class,
            parentColumns = ["id"],
            childColumns = ["brand_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["brand_id"])]
)
data class CarEntity(
    @PrimaryKey
    val id: Int,
    @ColumnInfo(name = "brand_id")
    val brandId: Int,
    val model: String,
    val year: Int,
    @ColumnInfo(name = "body_type")
    val bodyType: String,
    @ColumnInfo(name = "fuel_type")
    val fuelType: String,
    val engine: String,
    val horsepower: Int,
    val acceleration: Double,
    val consumption: Double,
    val transmission: String,
    val drivetrain: String,
    @ColumnInfo(name = "price_usd")
    val priceUsd: Int,
    @ColumnInfo(name = "image_url")
    val imageUrl: String,
    val description: String,
    @ColumnInfo(name = "safety_rating")
    val safetyRating: String
)