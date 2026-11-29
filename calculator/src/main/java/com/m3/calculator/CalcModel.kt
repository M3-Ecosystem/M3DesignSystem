package com.m3.calculator

import java.math.BigDecimal

/** État de la calculatrice : l'expression saisie et quelques indicateurs. */
data class CalcModel(
    val expression: String = "",
    /** Vrai juste après « = » : un chiffre démarre alors un nouveau calcul, un opérateur le prolonge. */
    val evaluated: Boolean = false,
    val error: Boolean = false,
    /** Unité des angles pour sin, cos, tan : degrés (vrai) ou radians. */
    val degrees: Boolean = true
)

sealed interface Key {
    data class Digit(val digit: Char) : Key
    data object Dot : Key
    data object Add : Key
    data object Subtract : Key
    data object Multiply : Key
    data object Divide : Key
    data object Power : Key
    data object Percent : Key
    data object Negate : Key
    data object Clear : Key
    data object Backspace : Key
    data object Equals : Key
    data object OpenParen : Key
    data object CloseParen : Key
    data object Factorial : Key
    data object Square : Key
    data object Reciprocal : Key
    data object ToggleAngle : Key
    data class Function(val name: String) : Key
    data class Constant(val symbol: Char) : Key
}

private const val MAX_DIGITS = 15
private val FUNCTION_PREFIXES = listOf("sin(", "cos(", "tan(", "log(", "ln(", "√(")
private val PLAIN_NUMBER = Regex("^−?[0-9.]+(E[+−]?[0-9]+)?$")

/** Début du dernier nombre saisi (chiffres, point, et exposant « E+30 » éventuel). */
private fun lastNumberStart(e: String): Int {
    var i = e.length
    while (i > 0) {
        val c = e[i - 1]
        when {
            c.isDigit() || c == '.' || c == 'E' -> i--
            (c == '+' || c == MINUS || c == '-') && i >= 2 && e[i - 2] == 'E' -> i--
            else -> break
        }
    }
    return i
}

private fun endsWithOperator(e: String) = e.isNotEmpty() && CalculatorEngine.isOperator(e.last())

private fun endsWithValue(e: String): Boolean {
    if (e.isEmpty()) return false
    val c = e.last()
    return c.isDigit() || c == ')' || c == '!' || c == 'π' || c == 'e'
}

private fun CalcModel.fresh(expression: String) = copy(expression = expression, evaluated = false, error = false)

fun CalcModel.press(key: Key): CalcModel = when (key) {
    is Key.Digit -> pressDigit(key.digit)
    Key.Dot -> pressDot()
    Key.Add -> pressOperator(PLUS)
    Key.Subtract -> pressOperator(MINUS)
    Key.Multiply -> pressOperator(TIMES)
    Key.Divide -> pressOperator(DIVIDE)
    Key.Power -> pressOperator(CARET)
    Key.Percent -> pressPercent()
    Key.Negate -> pressNegate()
    Key.Clear -> CalcModel(degrees = degrees)
    Key.Backspace -> pressBackspace()
    Key.Equals -> pressEquals()
    Key.OpenParen -> pressOpenParen()
    Key.CloseParen -> pressCloseParen()
    Key.Factorial -> pressPostfix("!")
    Key.Square -> pressPostfix("^2")
    Key.Reciprocal -> pressPostfix("^(" + MINUS + "1)")
    Key.ToggleAngle -> copy(degrees = !degrees)
    is Key.Function -> pressFunction(key.name)
    is Key.Constant -> pressConstant(key.symbol)
}

private fun CalcModel.pressDigit(d: Char): CalcModel {
    if (error || evaluated) return fresh(d.toString())
    val start = lastNumberStart(expression)
    val current = expression.substring(start)
    return when {
        current == "0" -> copy(expression = expression.substring(0, start) + d)
        current.count { it.isDigit() } >= MAX_DIGITS -> this
        else -> copy(expression = expression + d)
    }
}

private fun CalcModel.pressDot(): CalcModel {
    if (error || evaluated) return fresh("0.")
    val current = expression.substring(lastNumberStart(expression))
    return when {
        current.isEmpty() -> copy(expression = expression + "0.")
        '.' in current -> this
        else -> copy(expression = "$expression.")
    }
}

private fun CalcModel.pressOperator(op: Char): CalcModel {
    if (error) return fresh("").pressOperator(op)
    val e = expression
    if (e.isEmpty()) return if (op == MINUS) fresh(MINUS.toString()) else this
    if (e.endsWith("(")) return if (op == MINUS) copy(expression = e + op) else this
    if (!endsWithOperator(e)) return copy(expression = e + op, evaluated = false)
    if (e == MINUS.toString()) return this
    if (op == MINUS && (e.last() == TIMES || e.last() == DIVIDE || e.last() == CARET)) {
        return copy(expression = e + op)
    }
    val trimmed = e.trimEnd { CalculatorEngine.isOperator(it) }
    return if (trimmed.isEmpty() || trimmed.endsWith("(")) this else copy(expression = trimmed + op)
}

private fun CalcModel.pressPercent(): CalcModel {
    if (error) return this
    val start = lastNumberStart(expression)
    if (start == expression.length) return this
    val number = expression.substring(start).replace(MINUS, '-').toBigDecimalOrNull() ?: return this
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
        (start - 1 == 0 || (beforeBefore != null && (CalculatorEngine.isOperator(beforeBefore) || beforeBefore == '(')))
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
    error -> CalcModel(degrees = degrees)
    expression.isEmpty() -> this
    else -> {
        val prefix = FUNCTION_PREFIXES.firstOrNull { expression.endsWith(it) }
        copy(expression = expression.dropLast(prefix?.length ?: 1), evaluated = false)
    }
}

private fun CalcModel.pressEquals(): CalcModel {
    if (error || expression.isEmpty()) return this
    val cleaned = expression.trimEnd { CalculatorEngine.isOperator(it) }
    if (cleaned.isEmpty()) return this
    val value = CalculatorEngine.evaluate(cleaned, degrees) ?: return copy(error = true)
    return CalcModel(CalculatorEngine.format(value), evaluated = true, degrees = degrees)
}

private fun CalcModel.pressOpenParen(): CalcModel =
    if (error || evaluated) fresh("(") else copy(expression = "$expression(")

private fun CalcModel.pressCloseParen(): CalcModel {
    if (error || evaluated) return this
    val open = expression.count { it == '(' }
    val close = expression.count { it == ')' }
    if (open <= close || expression.isEmpty() || endsWithOperator(expression) || expression.endsWith("(")) return this
    return copy(expression = "$expression)")
}

/** Opérations qui s'appliquent à la valeur précédente : !, x², 1/x. */
private fun CalcModel.pressPostfix(text: String): CalcModel {
    if (error || !endsWithValue(expression)) return this
    return copy(expression = expression + text, evaluated = false)
}

private fun CalcModel.pressFunction(name: String): CalcModel =
    if (error || evaluated) fresh("$name(") else copy(expression = "$expression$name(")

private fun CalcModel.pressConstant(symbol: Char): CalcModel =
    if (error || evaluated) fresh(symbol.toString()) else copy(expression = expression + symbol)

/** Résultat provisoire affiché pendant la saisie, seulement si l'expression n'est pas un simple nombre. */
fun CalcModel.preview(): String? {
    if (error || evaluated || expression.isEmpty()) return null
    val cleaned = expression.trimEnd { CalculatorEngine.isOperator(it) }
    if (cleaned.isEmpty() || PLAIN_NUMBER.matches(cleaned)) return null
    return CalculatorEngine.evaluate(cleaned, degrees)?.let { CalculatorEngine.format(it) }
}

/** Valeur à copier : le résultat (ou le résultat provisoire), avec « - » ASCII et virgule décimale. */
fun CalcModel.clipboardText(): String? {
    if (error || expression.isEmpty()) return null
    val value = if (evaluated) expression else (preview() ?: expression)
    return value.replace(MINUS, '-').replace('.', ',')
}

/** Texte affiché : virgule décimale, espaces autour des opérateurs binaires. */
fun formatForDisplay(expression: String): String = buildString {
    expression.forEachIndexed { i, c ->
        val previous = expression.getOrNull(i - 1)
        val afterExponent = previous == 'E' && i >= 2 && expression[i - 2].isDigit()
        when {
            c == '.' -> append(',')
            CalculatorEngine.isOperator(c) && i > 0 && previous != null && previous != '(' &&
                !CalculatorEngine.isOperator(previous) && !afterExponent ->
                append(' ').append(c).append(' ')
            else -> append(c)
        }
    }
}
