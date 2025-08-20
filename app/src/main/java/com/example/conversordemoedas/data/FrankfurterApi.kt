package com.example.conversordemoedas.data

import retrofit2.http.GET
import retrofit2.http.Query

data class RatesResponse(
    val amount: Double,
    val base: String,
    val date: String,
    val rates: Map<String, Double>
)

interface FrankfurterApi {
    @GET("latest")
    suspend fun getRates(
        @Query("from") from: String,
        @Query("to") to: String
    ): RatesResponse

    @GET("currencies")
    suspend fun getCurrencies(): Map<String, String>
}