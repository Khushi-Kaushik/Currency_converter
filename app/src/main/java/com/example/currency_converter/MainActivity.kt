package com.example.currency_converter

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.currency_converter.databinding.ActivityMainBinding
import com.example.currency_converter.main.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collect
import android.util.Log
import kotlinx.coroutines.launch


@AndroidEntryPoint
class MainActivity : AppCompatActivity() {


    private val viewModel: MainViewModel by viewModels()
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnConvert.setOnClickListener {
            val amount = binding.etFrom.text.toString()
            val from = binding.spFromCurrency.selectedItem.toString()
            val to = binding.spToCurrency.selectedItem.toString()
            Log.d("MainActivity", "Convert clicked: $amount, from: $from, to: $to")
            viewModel.convert(amount, from, to)
        }

        lifecycleScope.launch {
            viewModel.conversion.collect { event ->
                Log.d("MainActivity", "Conversion event: $event")
                when (event) {
                    is MainViewModel.CurrencyEvent.Success -> {
                        binding.progressBar.isVisible = false
                        binding.tvResult.setTextColor(Color.BLACK)
                        binding.tvResult.text = event.resultText
                    }
                    is MainViewModel.CurrencyEvent.Failure -> {
                        binding.progressBar.isVisible = false
                        binding.tvResult.setTextColor(Color.RED)
                        binding.tvResult.text = event.errorText
                    }
                    is MainViewModel.CurrencyEvent.Loading -> {
                        binding.progressBar.isVisible = true
                    }
                    is MainViewModel.CurrencyEvent.Empty -> {
                        binding.progressBar.isVisible = false
                        binding.tvResult.text = ""
                    }
                }
            }
        }


    }
}
