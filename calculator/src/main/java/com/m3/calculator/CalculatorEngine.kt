package com.m3.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

const val PLUS = '+'
const val MINUS = '−'
const val TIMES = '×'
const val DIVIDE = '÷'

/** Évaluation d'expressions arithmétiques (+ − × ÷, priorité des opérateurs, signe unaire), en BigDecimal. */
object CalculatorEngine {
    private val mc = MathContext(15, RoundingMode.HALF_UP)

    fun isOperator(c: Char) = c == PLUS || c == MINUS || c == TIMES || c == DIVIDE

    private sealed interface Token {
        data class Num(val value: BigDecimal) : Token
        data class Op(val symbol: Char) : Token
    }

    /** Retourne null si l'expression est invalide ou si elle divise par zéro. */
    fun evaluate(expression: String): BigDecimal? {
        val tokens = tokenize(expression) ?: return null
        if (tokens.isEmpty()) return null
        var pos = 0

        fun number(): BigDecimal? {
            val token = tokens.getOrNull(pos) as? Token.Num ?: return null
            pos++
            return token.value
        }

        fun term(): BigDecimal? {
            var acc = number() ?: return null
            while (true) {
                val op = (tokens.getOrNull(pos) as? Token.Op)?.symbol
                if (op != TIMES && op != DIVIDE) return acc
                pos++
                val rhs = number() ?: return null
                acc = if (op == TIMES) {
                    acc.multiply(rhs, mc)
                } else {
                    if (rhs.signum() == 0) return null
                    acc.divide(rhs, mc)
                }
            }
        }

        fun sum(): BigDecimal? {
            var acc = term() ?: return null
            while (true) {
                val op = (tokens.getOrNull(pos) as? Token.Op)?.symbol
                if (op != PLUS && op != MINUS) return acc
                pos++
                val rhs = term() ?: return null
                acc = if (op == PLUS) acc.add(rhs, mc) else acc.subtract(rhs, mc)
            }
        }

        val result = sum() ?: return null
        return if (pos == tokens.size) result else null
    }

    private fun tokenize(s: String): List<Token>? {
        val out = mutableListOf<Token>()
        var i = 0
        var negative = false
        while (i < s.length) {
            val c = s[i]
            when {
                c.isDigit() || c == '.' -> {
                    var j = i
                    while (j < s.length && (s[j].isDigit() || s[j] == '.')) j++
                    val v = s.substring(i, j).toBigDecimalOrNull() ?: return null
                    out += Token.Num(if (negative) v.negate() else v)
                    negative = false
                    i = j
                    continue
                }
                c == MINUS && !negative && (out.isEmpty() || out.last() is Token.Op) -> negative = true
                isOperator(c) && !negative -> out += Token.Op(c)
                else -> return null
            }
            i++
        }
        return if (negative) null else out
    }

    /** Texte d'un résultat : 15 chiffres significatifs, sans zéros inutiles ni notation scientifique. */
    fun format(value: BigDecimal): String {
        var v = value.round(mc)
        v = if (v.signum() == 0) BigDecimal.ZERO else v.stripTrailingZeros()
        if (v.scale() < 0) v = v.setScale(0)
        return v.toPlainString().replace('-', MINUS)
    }
}
