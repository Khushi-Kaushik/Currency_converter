package com.example.currency_converter.data.model

import com.google.gson.annotations.SerializedName

data class CurrencyResponse(
    val success: Boolean,
    val timestamp: Long,
    val base: String,
    val date: String,
    val rates: Map<String, Double>
)
