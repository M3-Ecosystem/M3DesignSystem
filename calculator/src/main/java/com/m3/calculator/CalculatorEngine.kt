package com.m3.calculator

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode

const val PLUS = '+'
const val MINUS = '−'
const val TIMES = '×'
const val DIVIDE = '÷'
const val CARET = '^'
const val PERCENT = '%'

private val mc = MathContext(15, RoundingMode.HALF_UP)
private val mcFunctions = MathContext(12, RoundingMode.HALF_UP)
private val PI_VALUE = BigDecimal("3.14159265358979")
private val E_VALUE = BigDecimal("2.71828182845905")
private val FUNCTION_NAMES = listOf("sin", "cos", "tan", "log", "ln", "√")
private const val MAX_FACTORIAL = 30

/**
 * Évaluation d'expressions : + − × ÷ ^ ! parenthèses, fonctions (sin cos tan ln log √), constantes π et e,
 * multiplication implicite (2π, 2(3+4)), signe unaire, pourcentage. Les parenthèses ouvertes sont fermées automatiquement.
 *
 * Pourcentage, comme la calculatrice de Google : « 50% » vaut 0,5 et « 200×10% » vaut 20 ; mais dans « 100+10% » et
 * « 100−10% », le pourcentage porte sur ce qui précède (10 % de 100 : 110 et 90). « 100+(10)% » reste 100,1.
 */
object CalculatorEngine {
    fun isOperator(c: Char) = c == PLUS || c == MINUS || c == TIMES || c == DIVIDE || c == CARET

    /** Retourne null si l'expression est invalide ou hors domaine (division par zéro, √ d'un négatif…). */
    fun evaluate(expression: String, degrees: Boolean = true): BigDecimal? {
        val open = expression.count { it == '(' }
        val close = expression.count { it == ')' }
        if (close > open) return null
        val tokens = tokenize(expression + ")".repeat(open - close)) ?: return null
        if (tokens.isEmpty()) return null
        return Parser(tokens, degrees).parse()
    }

    /** Texte d'un résultat : 15 chiffres significatifs ; notation scientifique au-delà de 1E15 ou sous 1E-9. */
    fun format(value: BigDecimal): String {
        var v = value.round(mc)
        if (v.signum() == 0) return "0"
        v = v.stripTrailingZeros()
        val abs = v.abs()
        val text = if (abs >= BigDecimal("1E15") || abs < BigDecimal("1E-9")) {
            v.toString()
        } else {
            if (v.scale() < 0) v = v.setScale(0)
            v.toPlainString()
        }
        return text.replace('-', MINUS)
    }

    private sealed interface Token {
        data class Num(val value: BigDecimal) : Token
        data class Op(val symbol: Char) : Token
        data class Func(val name: String) : Token
        data class Const(val value: BigDecimal) : Token
        data object LParen : Token
        data object RParen : Token
        data object Fact : Token
        data object Percent : Token
    }

    private fun tokenize(s: String): List<Token>? {
        val out = mutableListOf<Token>()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                c.isDigit() || c == '.' -> {
                    var j = i
                    while (j < s.length && (s[j].isDigit() || s[j] == '.')) j++
                    if (j < s.length && s[j] == 'E') {
                        var k = j + 1
                        if (k < s.length && (s[k] == '+' || s[k] == MINUS || s[k] == '-')) k++
                        val digitsStart = k
                        while (k < s.length && s[k].isDigit()) k++
                        if (k > digitsStart) j = k
                    }
                    val value = s.substring(i, j).replace(MINUS, '-').toBigDecimalOrNull() ?: return null
                    out += Token.Num(value)
                    i = j
                }
                c == 'π' -> { out += Token.Const(PI_VALUE); i++ }
                c == '(' -> { out += Token.LParen; i++ }
                c == ')' -> { out += Token.RParen; i++ }
                c == '!' -> { out += Token.Fact; i++ }
                c == PERCENT -> { out += Token.Percent; i++ }
                isOperator(c) -> { out += Token.Op(c); i++ }
                else -> {
                    val name = FUNCTION_NAMES.firstOrNull { s.startsWith(it, i) }
                    when {
                        name != null -> { out += Token.Func(name); i += name.length }
                        c == 'e' -> { out += Token.Const(E_VALUE); i++ }
                        else -> return null
                    }
                }
            }
        }
        return out
    }

    private class Parser(private val tokens: List<Token>, private val degrees: Boolean) {
        private var pos = 0

        fun parse(): BigDecimal? {
            val v = sum() ?: return null
            return if (pos == tokens.size) v else null
        }

        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun isOp(symbol: Char) = (peek() as? Token.Op)?.symbol == symbol

        private fun sum(): BigDecimal? {
            var acc = term() ?: return null
            while (true) {
                val symbol = (peek() as? Token.Op)?.symbol
                if (symbol != PLUS && symbol != MINUS) return acc
                pos++
                // « A + B% » ou « A − B% » : B% est B pour cent de A (et non B ÷ 100).
                val rhs = if (isPlainPercent()) {
                    val n = (tokens[pos] as Token.Num).value
                    pos += 2
                    acc.multiply(n, mc).movePointLeft(2)
                } else {
                    term() ?: return null
                }
                acc = if (symbol == PLUS) acc.add(rhs, mc) else acc.subtract(rhs, mc)
            }
        }

        /** Vrai si les prochains jetons sont un nombre suivi de %, qui forment à eux seuls l'opérande de droite d'un + ou d'un −. */
        private fun isPlainPercent(): Boolean {
            if (tokens.getOrNull(pos) !is Token.Num || tokens.getOrNull(pos + 1) !is Token.Percent) return false
            val after = tokens.getOrNull(pos + 2)
            return after == null || after is Token.RParen || (after is Token.Op && (after.symbol == PLUS || after.symbol == MINUS))
        }

        private fun term(): BigDecimal? {
            var acc = unary() ?: return null
            while (true) {
                val t = peek()
                val symbol = (t as? Token.Op)?.symbol
                if (symbol == TIMES || symbol == DIVIDE) {
                    pos++
                    val rhs = unary() ?: return null
                    if (symbol == TIMES) {
                        acc = acc.multiply(rhs, mc)
                    } else {
                        if (rhs.signum() == 0) return null
                        acc = acc.divide(rhs, mc)
                    }
                } else if (t is Token.Num || t is Token.Const || t is Token.Func || t is Token.LParen) {
                    val rhs = power() ?: return null
                    acc = acc.multiply(rhs, mc)
                } else {
                    return acc
                }
            }
        }

        private fun unary(): BigDecimal? {
            if (isOp(MINUS)) {
                pos++
                return unary()?.negate()
            }
            return power()
        }

        private fun power(): BigDecimal? {
            val base = postfix() ?: return null
            if (isOp(CARET)) {
                pos++
                val exponent = unary() ?: return null
                return pow(base, exponent)
            }
            return base
        }

        private fun postfix(): BigDecimal? {
            var value = primary() ?: return null
            while (true) {
                when (peek()) {
                    is Token.Fact -> { pos++; value = factorial(value) ?: return null }
                    is Token.Percent -> { pos++; value = value.movePointLeft(2) }
                    else -> return value
                }
            }
        }

        private fun primary(): BigDecimal? {
            when (val t = peek()) {
                is Token.Num -> { pos++; return t.value }
                is Token.Const -> { pos++; return t.value }
                Token.LParen -> {
                    pos++
                    val v = sum() ?: return null
                    if (peek() !is Token.RParen) return null
                    pos++
                    return v
                }
                is Token.Func -> {
                    pos++
                    if (peek() !is Token.LParen) return null
                    pos++
                    val arg = sum() ?: return null
                    if (peek() !is Token.RParen) return null
                    pos++
                    return apply(t.name, arg)
                }
                else -> return null
            }
        }

        private fun isInteger(v: BigDecimal) = v.signum() == 0 || v.stripTrailingZeros().scale() <= 0

        private fun pow(base: BigDecimal, exponent: BigDecimal): BigDecimal? {
            if (isInteger(exponent)) {
                val n = exponent.toBigInteger()
                if (n.abs() > BigInteger.valueOf(1000)) return null
                val k = n.toInt()
                return if (k >= 0) {
                    base.pow(k, mc)
                } else {
                    if (base.signum() == 0) null else BigDecimal.ONE.divide(base.pow(-k, mc), mc)
                }
            }
            if (base.signum() < 0) return null
            if (base.signum() == 0) return if (exponent.signum() > 0) BigDecimal.ZERO else null
            return fromDouble(Math.pow(base.toDouble(), exponent.toDouble()))
        }

        private fun factorial(v: BigDecimal): BigDecimal? {
            if (v.signum() < 0 || !isInteger(v)) return null
            val n = v.toBigInteger()
            if (n > BigInteger.valueOf(MAX_FACTORIAL.toLong())) return null
            var r = BigInteger.ONE
            for (i in 2..n.toInt()) r = r.multiply(BigInteger.valueOf(i.toLong()))
            return BigDecimal(r)
        }

        private fun apply(name: String, x: BigDecimal): BigDecimal? = when (name) {
            "√" -> if (x.signum() < 0) null else fromDouble(Math.sqrt(x.toDouble()), digits = mc)
            "ln" -> if (x.signum() <= 0) null else fromDouble(Math.log(x.toDouble()))
            "log" -> if (x.signum() <= 0) null else fromDouble(Math.log10(x.toDouble()))
            "sin" -> fromDouble(Math.sin(angle(x)), snapZero = true)
            "cos" -> fromDouble(Math.cos(angle(x)), snapZero = true)
            "tan" -> tan(x)
            else -> null
        }

        private fun angle(x: BigDecimal) = if (degrees) Math.toRadians(x.toDouble()) else x.toDouble()

        private fun tan(x: BigDecimal): BigDecimal? {
            if (degrees && x.remainder(BigDecimal(180)).abs().compareTo(BigDecimal(90)) == 0) return null
            val a = angle(x)
            if (!degrees && Math.abs(Math.cos(a)) < 1e-12) return null
            return fromDouble(Math.tan(a), snapZero = true)
        }

        private fun fromDouble(d: Double, snapZero: Boolean = false, digits: MathContext = mcFunctions): BigDecimal? {
            if (d.isNaN() || d.isInfinite()) return null
            if (snapZero && Math.abs(d) < 1e-12) return BigDecimal.ZERO
            return BigDecimal(d).round(digits)
        }
    }
}
