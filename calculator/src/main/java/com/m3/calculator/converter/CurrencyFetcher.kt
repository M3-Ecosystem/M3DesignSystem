package com.m3.calculator.converter

import java.net.HttpURLConnection
import java.net.URL

/** Télécharge les taux de change (appel bloquant : à lancer hors du fil principal). */
object CurrencyFetcher {
    fun fetch(): CurrencyRates? {
        for (address in CurrencyCatalog.urls) {
            var connection: HttpURLConnection? = null
            try {
                connection = URL(address).openConnection() as HttpURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout = 8000
                connection.requestMethod = "GET"
                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val text = connection.inputStream.bufferedReader().use { it.readText() }
                    CurrencyCatalog.parse(text)?.let { return it }
                }
            } catch (_: Exception) {
                // adresse suivante
            } finally {
                connection?.disconnect()
            }
        }
        return null
    }
}
