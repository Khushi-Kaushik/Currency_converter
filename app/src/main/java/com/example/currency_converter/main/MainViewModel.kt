package com.example.currency_converter.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.currency_converter.data.model.Rates
import com.example.currency_converter.util.DispatcherProvider
import com.example.currency_converter.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.round
import android.util.Log

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: MainRepository,
    private val dispatchers: DispatcherProvider
) : ViewModel() {


    fun convert(
        amountStr: String,
        fromCurrency: String,
        toCurrency: String
    ) {
        Log.d("MainViewModel", "convert() called with amount: $amountStr, from: $fromCurrency, to: $toCurrency")
        val fromAmount = amountStr.toFloatOrNull()
        if (fromAmount == null) {
            Log.d("MainViewModel", "Invalid amount")
            _conversion.value = CurrencyEvent.Failure("Not a valid amount")
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _conversion.value = CurrencyEvent.Loading
            val ratesResponse = repository.getRates(fromCurrency)
            when (ratesResponse) {
                is Resource.Error -> {
                    Log.d("MainViewModel", "API error: ${ratesResponse.message}")
                    _conversion.value = CurrencyEvent.Failure(ratesResponse.message ?: "Unknown error")
                }
                is Resource.Success -> {
                    val rates = ratesResponse.data?.rates
                    Log.d("MainViewModel", "Rates received: ${rates?.keys}")
                    if (rates == null) {
                        _conversion.value = CurrencyEvent.Failure("Currency rates not available")
                        return@launch
                    }

                    val rate = getRateForCurrency(toCurrency, rates)
                    Log.d("MainViewModel", "Rate for $toCurrency = $rate")
                    if (rate == 0.0) {
                        _conversion.value = CurrencyEvent.Failure("Unexpected error or invalid currency")
                    } else {
                        val convertedCurrency = round(fromAmount * rate * 100) / 100
                        _conversion.value = CurrencyEvent.Success(
                            "$fromAmount $fromCurrency = $convertedCurrency $toCurrency"
                        )
                    }
                }
            }
        }
    }

    sealed class CurrencyEvent {
        class Success(val resultText: String) : CurrencyEvent()
        class Failure(val errorText: String) : CurrencyEvent()
        object Loading : CurrencyEvent()
        object Empty : CurrencyEvent()
    }
    private val _conversion = MutableStateFlow<CurrencyEvent>(CurrencyEvent.Empty)

    val conversion: StateFlow<CurrencyEvent> = _conversion

    private fun getRateForCurrency(currency: String, rates: Map<String, Double>): Double {
        return rates[currency] ?: 0.0
    }


}