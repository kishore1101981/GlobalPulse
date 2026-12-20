package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Zero-bloat real-time keyless currency API client using built-in HttpURLConnection + org.json.
 * 1. Primary: ExchangeRate-API Open Access (real-time, 160+ currencies incl. INR, AED, SGD, JPY).
 * 2. Secondary: Frankfurter ECB API.
 * 3. Tertiary: jsDelivr currency-api CDN mirror.
 */
class CurrencyApiClient {

    data class FetchResult(
        val ratesFromUsd: Map<String, Double>,
        val sourceLabel: String
    )

    suspend fun fetchLatestUsdRates(): Result<FetchResult> = withContext(Dispatchers.IO) {
        val primary = runCatching { fetchFromOpenErApi() }
        if (primary.isSuccess) return@withContext primary

        val secondary = runCatching { fetchFromFrankfurter() }
        if (secondary.isSuccess) return@withContext secondary

        runCatching { fetchFromJsDelivr() }
    }

    private fun fetchFromOpenErApi(): FetchResult {
        val body = httpGet("https://open.er-api.com/v6/latest/USD")
        val root = JSONObject(body)
        if (root.optString("result") != "success") {
            throw IllegalStateException("ExchangeRate-API did not return success")
        }
        val ratesObj = root.getJSONObject("rates")
        val rates = mutableMapOf("USD" to 1.0)
        val keys = ratesObj.keys()
        while (keys.hasNext()) {
            val code = keys.next().uppercase()
            val value = ratesObj.optDouble(code, -1.0)
            if (value > 0.0) rates[code] = value
        }
        return FetchResult(ratesFromUsd = rates, sourceLabel = "ExchangeRate Live")
    }

    private fun fetchFromFrankfurter(): FetchResult {
        val body = httpGet("https://api.frankfurter.app/latest?from=USD")
        val root = JSONObject(body)
        val ratesObj = root.getJSONObject("rates")
        val rates = mutableMapOf("USD" to 1.0)
        val keys = ratesObj.keys()
        while (keys.hasNext()) {
            val code = keys.next().uppercase()
            val value = ratesObj.optDouble(code, -1.0)
            if (value > 0.0) rates[code] = value
        }
        return FetchResult(ratesFromUsd = rates, sourceLabel = "Frankfurter ECB")
    }

    private fun fetchFromJsDelivr(): FetchResult {
        val body = httpGet(
            "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json"
        )
        val root = JSONObject(body)
        val usdObj = root.getJSONObject("usd")
        val rates = mutableMapOf("USD" to 1.0)
        val keys = usdObj.keys()
        while (keys.hasNext()) {
            val code = keys.next()
            val value = usdObj.optDouble(code, -1.0)
            if (value > 0.0) rates[code.uppercase()] = value
        }
        return FetchResult(ratesFromUsd = rates, sourceLabel = "Currency-API CDN")
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6_000
            readTimeout = 6_000
            setRequestProperty("Accept", "application/json")
            useCaches = false
        }
        return try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code from $urlString")
            }
            BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
