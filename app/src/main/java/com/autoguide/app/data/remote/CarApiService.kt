package com.autoguide.app.data.remote

import retrofit2.http.GET

interface CarApiService {

    @GET("e1cddaf5993d230c606f")
    suspend fun getCatalog(): CatalogResponseDto
}