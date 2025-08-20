package com.example.conversordemoedas

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.conversordemoedas.data.Network
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etAmount = findViewById<EditText>(R.id.etAmount)
        val spFrom = findViewById<Spinner>(R.id.spFrom)
        val spTo = findViewById<Spinner>(R.id.spTo)
        val btnConvert = findViewById<Button>(R.id.btnConvert)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        lifecycleScope.launch {
            try {
                val currenciesMap = Network.api.getCurrencies()
                val currencies = currenciesMap.keys.map { it.uppercase() }.distinct().sorted()
                val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_item, currencies)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spFrom.adapter = adapter
                spTo.adapter = adapter
                val brlIndex = currencies.indexOf("BRL")
                val usdIndex = currencies.indexOf("USD")
                if (brlIndex >= 0) spFrom.setSelection(brlIndex)
                if (usdIndex >= 0) spTo.setSelection(usdIndex)
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Erro ao carregar moedas", Toast.LENGTH_LONG).show()
            }
        }

        btnConvert.setOnClickListener {
            val amount = etAmount.text.toString().toDoubleOrNull()
            val fromCurrency = spFrom.selectedItem?.toString() ?: ""
            val toCurrency = spTo.selectedItem?.toString() ?: ""
            if (amount == null || amount <= 0.0) {
                tvResult.text = "Digite um valor válido"
                tvStatus.text = ""
                return@setOnClickListener
            }
            if (fromCurrency.isBlank() || toCurrency.isBlank()) {
                tvResult.text = "Selecione as moedas"
                tvStatus.text = ""
                return@setOnClickListener
            }
            lifecycleScope.launch {
                try {
                    val response = Network.api.getRates(from = fromCurrency, to = toCurrency)
                    val rate = response.rates[toCurrency] ?: if (fromCurrency == toCurrency) 1.0 else null
                    if (rate != null) {
                        val converted = amount * rate
                        tvResult.text = "Resultado: %.2f %s".format(converted, toCurrency)
                        tvStatus.text = "1 $fromCurrency = %.6f $toCurrency • ${response.date}".format(rate)
                    } else {
                        tvResult.text = "Cotação indisponível"
                        tvStatus.text = ""
                    }
                } catch (e: Exception) {
                    tvResult.text = "Falha: ${e.message}"
                    tvStatus.text = ""
                }
            }
        }
    }
}