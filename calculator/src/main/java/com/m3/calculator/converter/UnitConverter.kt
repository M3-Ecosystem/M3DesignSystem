package com.m3.calculator.converter

import com.m3.calculator.CalculatorEngine
import com.m3.calculator.MINUS
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Conversion entre deux unités d'une même catégorie, en BigDecimal (34 chiffres de travail). */
object UnitConverter {
    private val mc = MathContext(34)

    private fun toBase(unit: UnitDef, value: BigDecimal): BigDecimal? = when (unit.kind) {
        UnitKind.LINEAR -> unit.factor.multiply(value, mc).add(unit.offset, mc)
        UnitKind.DBM -> {
            val watts = Math.pow(10.0, value.toDouble() / 10.0) / 1000.0
            if (watts.isNaN() || watts.isInfinite()) null else BigDecimal(watts)
        }
    }

    private fun fromBase(unit: UnitDef, base: BigDecimal): BigDecimal? = when (unit.kind) {
        UnitKind.LINEAR -> base.subtract(unit.offset, mc).divide(unit.factor, mc)
        UnitKind.DBM -> {
            if (base.signum() <= 0) null else {
                val dbm = 10.0 * Math.log10(base.toDouble() * 1000.0)
                if (dbm.isNaN() || dbm.isInfinite()) null else BigDecimal(dbm).round(MathContext(14))
            }
        }
    }

    /** Retourne null si le résultat n'est pas défini (ex. dBm d'une puissance nulle ou négative). */
    fun convert(value: BigDecimal, from: UnitDef, to: UnitDef): BigDecimal? {
        if (from.id == to.id) return value
        val base = toBase(from, value) ?: return null
        return fromBase(to, base)
    }

    /** Texte d'un résultat : 15 chiffres significatifs, virgule décimale. */
    fun format(value: BigDecimal?): String =
        if (value == null) "—" else CalculatorEngine.format(value).replace('.', ',')

    /**
     * Montant d'une devise : 2 décimales à partir de 1 (« 12,50 »), 4 chiffres significatifs en dessous (« 0,006123 »)
     * pour ne pas écraser les petits montants (1 yen en euros). Les très grands montants gardent le format général.
     */
    fun formatMoney(value: BigDecimal?): String {
        if (value == null) return "—"
        val abs = value.abs()
        return when {
            value.signum() == 0 -> "0"
            abs >= BigDecimal("1E15") -> format(value)
            abs >= BigDecimal.ONE -> value.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',').replace('-', MINUS)
            else -> value.round(MathContext(4, RoundingMode.HALF_UP)).stripTrailingZeros().toPlainString().replace('.', ',').replace('-', MINUS)
        }
    }

    private const val NO_BREAK_SPACE = '\u00A0'

    /**
     * Sépare les milliers de la partie entière avec une espace insécable (« 2 396 629,2926739 »).
     * Les notations scientifiques et les textes non numériques restent inchangés.
     */
    fun group(text: String): String {
        if ('E' in text) return text
        val negative = text.startsWith(MINUS)
        val body = if (negative) text.drop(1) else text
        val comma = body.indexOf(',')
        val integer = if (comma >= 0) body.substring(0, comma) else body
        val rest = if (comma >= 0) body.substring(comma) else ""
        if (integer.isEmpty() || !integer.all { it.isDigit() }) return text
        val grouped = integer.reversed().chunked(3).joinToString(NO_BREAK_SPACE.toString()).reversed()
        return (if (negative) MINUS.toString() else "") + grouped + rest
    }

    /** Texte court (6 chiffres significatifs) pour la ligne « 1 m = 3,28084 ft ». */
    fun formatShort(value: BigDecimal?): String {
        if (value == null) return "—"
        val rounded = value.round(MathContext(6))
        return CalculatorEngine.format(rounded).replace('.', ',')
    }
}

/** Saisie d'un nombre au clavier du convertisseur (chiffres, virgule, signe, retour, effacement). */
data class NumberInput(val text: String = "") {
    fun digit(d: Char): NumberInput {
        val digits = text.count { it.isDigit() }
        if (digits >= MAX_DIGITS) return this
        return when (text.trimStart(MINUS)) {
            "0" -> NumberInput(text.dropLast(1) + d)
            else -> NumberInput(text + d)
        }
    }

    fun dot(): NumberInput = when {
        '.' in text -> this
        text.isEmpty() || text == MINUS.toString() -> NumberInput(text + "0.")
        else -> NumberInput("$text.")
    }

    fun negate(): NumberInput = when {
        text.isEmpty() -> NumberInput(MINUS.toString())
        text.startsWith(MINUS) -> NumberInput(text.drop(1))
        else -> NumberInput(MINUS + text)
    }

    fun backspace(): NumberInput = NumberInput(text.dropLast(1))
    fun clear(): NumberInput = NumberInput()

    /** Valeur saisie ; 0 si le texte est vide ou incomplet. */
    fun value(): BigDecimal = text.replace(MINUS, '-').toBigDecimalOrNull() ?: BigDecimal.ZERO

    /** Texte affiché : « 0 » si vide, virgule décimale, milliers séparés si [grouped]. */
    fun display(grouped: Boolean = false): String {
        val shown = if (text.isEmpty()) "0" else text.replace('.', ',')
        return if (grouped) UnitConverter.group(shown) else shown
    }

    private companion object {
        const val MAX_DIGITS = 15
    }
}

private operator fun Char.plus(other: String): String = this.toString() + other
