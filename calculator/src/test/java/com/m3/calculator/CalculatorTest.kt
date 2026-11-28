package com.m3.calculator

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorTest {
    /** Joue une suite de touches : chiffres, '.', + - * / = C (effacer) B (retour) P (%) N (±). */
    private fun run(keys: String): CalcModel = keys.fold(CalcModel()) { model, c ->
        model.press(
            when (c) {
                in '0'..'9' -> Key.Digit(c)
                '.' -> Key.Dot
                '+' -> Key.Add
                '-' -> Key.Subtract
                '*' -> Key.Multiply
                '/' -> Key.Divide
                '=' -> Key.Equals
                'C' -> Key.Clear
                'B' -> Key.Backspace
                'P' -> Key.Percent
                'N' -> Key.Negate
                else -> error("touche inconnue : $c")
            }
        )
    }

    @Test fun priorityOfOperators() = assertEquals(BigDecimal("14"), CalculatorEngine.evaluate("2+3×4"))
    @Test fun decimalDivision() = assertEquals(BigDecimal("2.5"), CalculatorEngine.evaluate("10÷4"))
    @Test fun noBinaryFloatingErrors() = assertEquals("0.3", CalculatorEngine.format(CalculatorEngine.evaluate("0.1+0.2")!!))
    @Test fun divisionByZeroIsNull() = assertNull(CalculatorEngine.evaluate("5÷0"))
    @Test fun unaryMinus() = assertEquals(BigDecimal("6"), CalculatorEngine.evaluate("−2×−3"))
    @Test fun invalidExpressionIsNull() = assertNull(CalculatorEngine.evaluate("5×"))
    @Test fun repeatingDivisionIsRounded() = assertEquals("0.333333333333333", CalculatorEngine.format(CalculatorEngine.evaluate("1÷3")!!))

    @Test fun basicCalculation() = assertEquals("24", run("12+3*4=").expression)
    @Test fun divisionByZeroShowsError() = assertTrue(run("5/0=").error)
    @Test fun operatorReplacesPreviousOperator() = assertEquals("5×3", run("5+*3").expression)
    @Test fun minusAfterTimesIsUnary() = assertEquals("−6", run("2*-3=").expression)
    @Test fun negateEmptyNumber() = assertEquals("−5", run("5N").expression)
    @Test fun negateAfterMinusFlipsOperator() = assertEquals("5+3", run("5-3N").expression)
    @Test fun percentOfNumber() = assertEquals("10", run("200*5P=").expression)
    @Test fun digitAfterResultStartsNewCalculation() = assertEquals("8", run("7+1=8").expression)
    @Test fun operatorAfterResultContinues() = assertEquals("8+1", run("7+1=+1").expression)
    @Test fun resultThenOperatorKeepsResult() = assertEquals("8+", run("7+1=+").expression)
    @Test fun secondDotIsIgnored() = assertEquals("1.55", run("1.5.5").expression)
    @Test fun leadingZerosCollapse() = assertEquals("0", run("00").expression)
    @Test fun leadingZeroThenDigit() = assertEquals("7", run("07").expression)
    @Test fun dotAfterOperatorAddsZero() = assertEquals("5+0.", run("5+.").expression)
    @Test fun backspaceRemovesLastCharacter() = assertEquals("1", run("12B").expression)
    @Test fun backspaceOnEmptyIsHarmless() = assertEquals("", run("B").expression)
    @Test fun clearResetsEverything() = assertEquals(CalcModel(), run("5/0=C"))
    @Test fun numberLengthIsLimited() = assertEquals(15, run("9".repeat(20)).expression.length)
    @Test fun previewShowsPartialResult() = assertEquals("14", run("2+3*4").preview())
    @Test fun previewHiddenForPlainNumber() = assertNull(run("123").preview())
    @Test fun displayFormat() = assertEquals("1,5 × 2", formatForDisplay("1.5×2"))
    @Test fun displayKeepsUnaryMinusTight() = assertEquals("2 × −3", formatForDisplay("2×−3"))
}
