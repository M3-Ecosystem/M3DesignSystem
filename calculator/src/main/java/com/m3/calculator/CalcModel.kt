package com.m3.calculator

import java.math.BigDecimal

/** État de la calculatrice : l'expression saisie et deux indicateurs. */
data class CalcModel(
    val expression: String = "",
    /** Vrai juste après « = » : un chiffre démarre alors un nouveau calcul, un opérateur le prolonge. */
    val evaluated: Boolean = false,
    val error: Boolean = false
)

sealed interface Key {
    data class Digit(val digit: Char) : Key
    data object Dot : Key
    data object Add : Key
    data object Subtract : Key
    data object Multiply : Key
    data object Divide : Key
    data object Percent : Key
    data object Negate : Key
    data object Clear : Key
    data object Backspace : Key
    data object Equals : Key
}

private const val MAX_DIGITS = 15

private fun lastNumberStart(e: String): Int {
    var i = e.length
    while (i > 0 && (e[i - 1].isDigit() || e[i - 1] == '.')) i--
    return i
}

private fun endsWithOperator(e: String) = e.isNotEmpty() && CalculatorEngine.isOperator(e.last())

fun CalcModel.press(key: Key): CalcModel = when (key) {
    is Key.Digit -> pressDigit(key.digit)
    Key.Dot -> pressDot()
    Key.Add -> pressOperator(PLUS)
    Key.Subtract -> pressOperator(MINUS)
    Key.Multiply -> pressOperator(TIMES)
    Key.Divide -> pressOperator(DIVIDE)
    Key.Percent -> pressPercent()
    Key.Negate -> pressNegate()
    Key.Clear -> CalcModel()
    Key.Backspace -> pressBackspace()
    Key.Equals -> pressEquals()
}

private fun CalcModel.pressDigit(d: Char): CalcModel {
    if (error || evaluated) return CalcModel(d.toString())
    val start = lastNumberStart(expression)
    val current = expression.substring(start)
    return when {
        current == "0" -> copy(expression = expression.substring(0, start) + d)
        current.count { it.isDigit() } >= MAX_DIGITS -> this
        else -> copy(expression = expression + d)
    }
}

private fun CalcModel.pressDot(): CalcModel {
    if (error || evaluated) return CalcModel("0.")
    val current = expression.substring(lastNumberStart(expression))
    return when {
        current.isEmpty() -> copy(expression = expression + "0.")
        '.' in current -> this
        else -> copy(expression = "$expression.")
    }
}

private fun CalcModel.pressOperator(op: Char): CalcModel {
    if (error) return CalcModel().pressOperator(op)
    val e = expression
    if (e.isEmpty()) return if (op == MINUS) CalcModel(MINUS.toString()) else this
    if (!endsWithOperator(e)) return copy(expression = e + op, evaluated = false)
    if (e == MINUS.toString()) return this
    if (op == MINUS && (e.last() == TIMES || e.last() == DIVIDE)) return copy(expression = e + op)
    val trimmed = e.trimEnd { CalculatorEngine.isOperator(it) }
    return if (trimmed.isEmpty()) this else copy(expression = trimmed + op)
}

private fun CalcModel.pressPercent(): CalcModel {
    if (error) return this
    val start = lastNumberStart(expression)
    if (start == expression.length) return this
    val number = expression.substring(start).toBigDecimalOrNull() ?: return this
    val value = number.divide(BigDecimal(100))
    return copy(expression = expression.substring(0, start) + CalculatorEngine.format(value))
}

private fun CalcModel.pressNegate(): CalcModel {
    if (error) return this
    val e = expression
    val start = lastNumberStart(e)
    if (start == e.length) return this
    val before = e.getOrNull(start - 1)
    val beforeBefore = e.getOrNull(start - 2)
    val unary = before == MINUS &&
        (start - 1 == 0 || (beforeBefore != null && CalculatorEngine.isOperator(beforeBefore)))
    val tail = e.substring(start)
    val newExpression = when {
        unary -> e.substring(0, start - 1) + tail
        before == MINUS -> e.substring(0, start - 1) + PLUS + tail
        before == PLUS -> e.substring(0, start - 1) + MINUS + tail
        else -> e.substring(0, start) + MINUS + tail
    }
    return copy(expression = newExpression)
}

private fun CalcModel.pressBackspace(): CalcModel = when {
    error -> CalcModel()
    expression.isEmpty() -> this
    else -> copy(expression = expression.dropLast(1), evaluated = false)
}

private fun CalcModel.pressEquals(): CalcModel {
    if (error || expression.isEmpty()) return this
    val cleaned = expression.trimEnd { CalculatorEngine.isOperator(it) }
    if (cleaned.isEmpty()) return this
    val value = CalculatorEngine.evaluate(cleaned) ?: return copy(error = true)
    return CalcModel(CalculatorEngine.format(value), evaluated = true)
}

/** Résultat provisoire affiché pendant la saisie, seulement s'il y a une vraie opération. */
fun CalcModel.preview(): String? {
    if (error || evaluated || expression.isEmpty()) return null
    val cleaned = expression.trimEnd { CalculatorEngine.isOperator(it) }
    if (cleaned.isEmpty()) return null
    if (cleaned.drop(1).none { CalculatorEngine.isOperator(it) }) return null
    return CalculatorEngine.evaluate(cleaned)?.let { CalculatorEngine.format(it) }
}

/** Texte affiché : virgule décimale, espaces autour des opérateurs binaires. */
fun formatForDisplay(expression: String): String = buildString {
    expression.forEachIndexed { i, c ->
        when {
            c == '.' -> append(',')
            CalculatorEngine.isOperator(c) && i > 0 && !CalculatorEngine.isOperator(expression[i - 1]) ->
                append(' ').append(c).append(' ')
            else -> append(c)
        }
    }
}
