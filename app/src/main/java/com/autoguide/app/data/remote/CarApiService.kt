package com.autoguide.app.data.remote

import retrofit2.http.GET

interface CarApiService {

    @GET("data/cars_catalog.json")
    suspend fun getCatalog(): CatalogResponseDto
}