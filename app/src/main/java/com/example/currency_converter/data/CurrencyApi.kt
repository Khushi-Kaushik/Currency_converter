package com.example.currency_converter.data

import com.example.currency_converter.data.model.CurrencyResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

// Define the API interface
interface CurrencyApi {


        @GET("latest")
        suspend fun getRates(
            @Query("access_key") accesskey: String,
            @Query("base") base: String
        ): Response<CurrencyResponse>



}
