package com.example.supplynestinventory.api

import retrofit2.http.GET
import retrofit2.http.Query

interface UpcItemDbService {
    @GET("lookup")
    suspend fun lookupBarcode(@Query("upc") upc: String): UpcItemDbResponse
}

