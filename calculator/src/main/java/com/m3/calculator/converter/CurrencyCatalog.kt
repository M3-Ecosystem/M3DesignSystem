package com.m3.calculator.converter

import java.math.BigDecimal
import java.math.MathContext

/** Taux de change : 1 euro = rates[code] unités de la devise. */
data class CurrencyRates(val date: String, val perEuro: Map<String, BigDecimal>)

/**
 * Devises proposées et lecture des taux fournis par fawazahmed0/currency-api
 * (https://github.com/fawazahmed0/exchange-api), au format {"date":"2025-01-01","eur":{"usd":1.08,...}}.
 */
object CurrencyCatalog {
    private val mc = MathContext(34)

    /** Code ISO → nom français. */
    val names: Map<String, String> = linkedMapOf(
        "EUR" to "Euro", "USD" to "Dollar américain", "GBP" to "Livre sterling", "JPY" to "Yen japonais",
        "CHF" to "Franc suisse", "CAD" to "Dollar canadien", "AUD" to "Dollar australien",
        "NZD" to "Dollar néo-zélandais", "CNY" to "Yuan renminbi", "HKD" to "Dollar de Hong Kong",
        "SGD" to "Dollar de Singapour", "INR" to "Roupie indienne", "KRW" to "Won sud-coréen",
        "RUB" to "Rouble russe", "BRL" to "Réal brésilien", "MXN" to "Peso mexicain", "ARS" to "Peso argentin",
        "CLP" to "Peso chilien", "COP" to "Peso colombien", "PEN" to "Sol péruvien", "ZAR" to "Rand sud-africain",
        "NGN" to "Naira nigérian", "GHS" to "Cedi ghanéen", "KES" to "Shilling kényan", "EGP" to "Livre égyptienne",
        "MAD" to "Dirham marocain", "TND" to "Dinar tunisien", "DZD" to "Dinar algérien",
        "XOF" to "Franc CFA (BCEAO)", "XAF" to "Franc CFA (BEAC)", "TRY" to "Livre turque",
        "AED" to "Dirham des Émirats", "SAR" to "Riyal saoudien", "QAR" to "Riyal qatari",
        "ILS" to "Shekel israélien", "SEK" to "Couronne suédoise", "NOK" to "Couronne norvégienne",
        "DKK" to "Couronne danoise", "PLN" to "Zloty polonais", "CZK" to "Couronne tchèque",
        "HUF" to "Forint hongrois", "RON" to "Leu roumain", "UAH" to "Hryvnia ukrainienne",
        "THB" to "Baht thaïlandais", "VND" to "Dong vietnamien", "IDR" to "Roupie indonésienne",
        "MYR" to "Ringgit malaisien", "PHP" to "Peso philippin", "PKR" to "Roupie pakistanaise",
        "BDT" to "Taka bangladais"
    )

    /** Adresses essayées dans l'ordre : le CDN jsDelivr puis le miroir Cloudflare Pages. */
    val urls: List<String> = listOf(
        "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/eur.json",
        "https://latest.currency-api.pages.dev/v1/currencies/eur.json"
    )

    /** Extrait les taux du JSON, sans bibliothèque. Retourne null si le format n'est pas reconnu. */
    fun parse(json: String): CurrencyRates? {
        val date = Regex("\"date\"\\s*:\\s*\"([^\"]+)\"").find(json)?.groupValues?.get(1) ?: return null
        val start = json.indexOf("\"eur\"")
        if (start < 0) return null
        val open = json.indexOf('{', start)
        val close = json.indexOf('}', open)
        if (open < 0 || close < 0) return null
        val body = json.substring(open + 1, close)
        val map = LinkedHashMap<String, BigDecimal>()
        Regex("\"([a-z0-9]+)\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?)").findAll(body).forEach { m ->
            val value = m.groupValues[2].toBigDecimalOrNull()
            if (value != null && value.signum() > 0) map[m.groupValues[1].uppercase()] = value
        }
        map["EUR"] = BigDecimal.ONE
        return if (map.size > 1) CurrencyRates(date, map) else null
    }

    /** Unités de devise (base : euro) pour les taux connus, dans l'ordre du catalogue. */
    fun units(rates: CurrencyRates): List<UnitDef> = names.mapNotNull { (code, name) ->
        val rate = rates.perEuro[code] ?: return@mapNotNull null
        UnitDef(code, name, code, BigDecimal.ONE.divide(rate, mc))
    }

    /** Texte conservé en cache : première ligne = date, puis « CODE=taux » par ligne. */
    fun encode(rates: CurrencyRates): String =
        rates.date + "\n" + rates.perEuro.entries.joinToString("\n") { it.key + "=" + it.value.toPlainString() }

    fun decode(text: String): CurrencyRates? {
        val lines = text.lines().filter { it.isNotBlank() }
        if (lines.size < 2) return null
        val map = LinkedHashMap<String, BigDecimal>()
        for (line in lines.drop(1)) {
            val parts = line.split('=')
            val value = parts.getOrNull(1)?.toBigDecimalOrNull() ?: continue
            map[parts[0]] = value
        }
        return if (map.size > 1) CurrencyRates(lines[0], map) else null
    }
}
