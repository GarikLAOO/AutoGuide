package com.autoguide.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "brands")
data class BrandEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val country: String,
    @ColumnInfo(name = "logo_url")
    val logoUrl: String
)