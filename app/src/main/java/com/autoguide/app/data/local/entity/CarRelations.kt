package com.autoguide.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class CarWithBrand(
    @Embedded val car: CarEntity,
    @Relation(
        parentColumn = "brand_id",
        entityColumn = "id"
    )
    val brand: BrandEntity
)

data class GarageCarWithDetails(
    @Embedded val garageItem: GarageItemEntity,
    @Relation(
        entity = CarEntity::class,
        parentColumn = "car_id",
        entityColumn = "id"
    )
    val carWithBrand: CarWithBrand
)