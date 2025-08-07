package com.example.currency_converter.main

import com.example.currency_converter.data.CurrencyApi
import com.example.currency_converter.data.model.CurrencyResponse
import com.example.currency_converter.util.Resource
import javax.inject.Inject
import android.util.Log


class DefaultRepository @Inject constructor(
    private val api: CurrencyApi
) : MainRepository {

    companion object {
        private const val API_KEY = "6cb973fd863a1ba69a89f4162a349bae"
    }

    override suspend fun getRates(base: String): Resource<CurrencyResponse> {
        Log.d("DefaultRepository", "Fetching rates for base: $base")
        return try {
            val response = api.getRates(accesskey = API_KEY, base = "EUR")
            Log.d("DefaultRepository", "Response code: ${response.code()}")
            val result = response.body()
            if (response.isSuccessful && result != null) {
                Log.d("DefaultRepository", "Rates received: ${result.rates.keys}")
                Resource.Success(result)
            } else {
                Log.e("DefaultRepository", "Error: ${response.message()}")
                Resource.Error(response.message())
            }
        } catch (e: Exception) {
            Log.e("DefaultRepository", "Exception: ${e.message}")
            Resource.Error(e.message ?: "An error occurred")
        }
    }

}
