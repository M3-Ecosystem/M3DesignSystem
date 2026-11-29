package com.m3.calculator.converter

import android.content.Context

/** Mémorise la catégorie, les unités choisies, les unités épinglées et les derniers taux de change. */
class ConverterStore(context: Context) {
    private val prefs = context.getSharedPreferences("m3_converter", Context.MODE_PRIVATE)

    fun lastCategory(): UnitCategory =
        runCatching { UnitCategory.valueOf(prefs.getString("category", "") ?: "") }.getOrDefault(UnitCategory.LENGTH)

    fun saveCategory(category: UnitCategory) {
        prefs.edit().putString("category", category.name).apply()
    }

    fun fromUnit(category: UnitCategory): String = prefs.getString("from_${category.name}", category.defaultFrom) ?: category.defaultFrom
    fun toUnit(category: UnitCategory): String = prefs.getString("to_${category.name}", category.defaultTo) ?: category.defaultTo

    fun saveUnits(category: UnitCategory, from: String, to: String) {
        prefs.edit().putString("from_${category.name}", from).putString("to_${category.name}", to).apply()
    }

    fun pins(category: UnitCategory): Set<String> =
        (prefs.getString("pins_${category.name}", "") ?: "").split(',').filter { it.isNotEmpty() }.toSet()

    fun savePins(category: UnitCategory, pins: Set<String>) {
        prefs.edit().putString("pins_${category.name}", pins.joinToString(",")).apply()
    }

    fun loadRates(): CurrencyRates? = prefs.getString("rates", null)?.let { CurrencyCatalog.decode(it) }

    fun saveRates(rates: CurrencyRates) {
        prefs.edit().putString("rates", CurrencyCatalog.encode(rates)).putLong("rates_time", System.currentTimeMillis()).apply()
    }

    fun ratesAgeMillis(): Long = System.currentTimeMillis() - prefs.getLong("rates_time", 0L)
}
