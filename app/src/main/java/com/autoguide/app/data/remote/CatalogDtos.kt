package com.autoguide.app.data.remote

import com.autoguide.app.data.local.entity.BrandEntity
import com.autoguide.app.data.local.entity.CarEntity
import com.google.gson.annotations.SerializedName

data class CatalogResponseDto(
    val brands: List<BrandDto>,
    val cars: List<CarDto>
)

data class BrandDto(
    val id: Int,
    val name: String,
    val country: String,
    @SerializedName("logo_url") val logoUrl: String
)

data class CarDto(
    val id: Int,
    @SerializedName("brand_id") val brandId: Int,
    val model: String,
    val year: Int,
    @SerializedName("body_type") val bodyType: String,
    @SerializedName("fuel_type") val fuelType: String,
    val engine: String,
    val horsepower: Int,
    val acceleration: Double,
    val consumption: Double,
    val transmission: String,
    val drivetrain: String,
    @SerializedName("price_usd") val priceUsd: Int,
    @SerializedName("image_url") val imageUrl: String,
    val description: String,
    @SerializedName("safety_rating") val safetyRating: String
)

fun BrandDto.toEntity(): BrandEntity = BrandEntity(
    id = id,
    name = name,
    country = country,
    logoUrl = logoUrl
)

fun CarDto.toEntity(): CarEntity = CarEntity(
    id = id,
    brandId = brandId,
    model = model,
    year = year,
    bodyType = bodyType,
    fuelType = fuelType,
    engine = engine,
    horsepower = horsepower,
    acceleration = acceleration,
    consumption = consumption,
    transmission = transmission,
    drivetrain = drivetrain,
    priceUsd = priceUsd,
    imageUrl = imageUrl,
    description = description,
    safetyRating = safetyRating
)