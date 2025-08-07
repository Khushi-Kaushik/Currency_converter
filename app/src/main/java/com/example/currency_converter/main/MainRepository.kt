package com.example.currency_converter.main

import com.example.currency_converter.data.model.CurrencyResponse

import com.example.currency_converter.util.Resource

interface MainRepository {
    suspend fun getRates(base: String): Resource<CurrencyResponse>
}