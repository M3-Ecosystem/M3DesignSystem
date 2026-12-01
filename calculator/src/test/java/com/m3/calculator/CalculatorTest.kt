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

    private fun press(model: CalcModel, vararg keys: Key): CalcModel = keys.fold(model) { m, k -> m.press(k) }
    private fun value(expression: String, degrees: Boolean = true) =
        CalculatorEngine.evaluate(expression, degrees)?.let { CalculatorEngine.format(it) }

    // --- moteur de base ---
    @Test fun priorityOfOperators() = assertEquals(BigDecimal("14"), CalculatorEngine.evaluate("2+3×4"))
    @Test fun decimalDivision() = assertEquals(BigDecimal("2.5"), CalculatorEngine.evaluate("10÷4"))
    @Test fun noBinaryFloatingErrors() = assertEquals("0.3", value("0.1+0.2"))
    @Test fun divisionByZeroIsNull() = assertNull(CalculatorEngine.evaluate("5÷0"))
    @Test fun unaryMinus() = assertEquals(BigDecimal("6"), CalculatorEngine.evaluate("−2×−3"))
    @Test fun invalidExpressionIsNull() = assertNull(CalculatorEngine.evaluate("5×"))
    @Test fun repeatingDivisionIsRounded() = assertEquals("0.333333333333333", value("1÷3"))

    // --- moteur scientifique ---
    @Test fun parentheses() = assertEquals("20", value("(2+3)×4"))
    @Test fun unclosedParenthesesAreClosed() = assertEquals("5", value("(2+3"))
    @Test fun extraClosingParenthesisIsInvalid() = assertNull(value("2+3)"))
    @Test fun implicitMultiplication() = assertEquals("14", value("2(3+4)"))
    @Test fun implicitMultiplicationWithPi() = assertEquals("6.28318530717958", value("2π"))
    @Test fun powerIsRightAssociative() = assertEquals("512", value("2^3^2"))
    @Test fun powerPrecedence() = assertEquals("14", value("2+3×2^2"))
    @Test fun powerWithNegativeExponent() = assertEquals("0.5", value("2^−1"))
    @Test fun unaryMinusBelowPower() = assertEquals("−4", value("−2^2"))
    @Test fun integerPower() = assertEquals("1024", value("2^10"))
    @Test fun fractionalPower() = assertEquals("3", value("9^0.5"))
    @Test fun factorial() = assertEquals("120", value("5!"))
    @Test fun factorialOfZero() = assertEquals("1", value("0!"))
    @Test fun factorialTooLargeIsNull() = assertNull(value("31!"))
    @Test fun factorialOfDecimalIsNull() = assertNull(value("2.5!"))
    @Test fun squareRoot() = assertEquals("4", value("√(16)"))
    @Test fun squareRootOfNegativeIsNull() = assertNull(value("√(−1)"))
    @Test fun sineInDegrees() = assertEquals("0.5", value("sin(30)"))
    @Test fun cosineInDegrees() = assertEquals("0.5", value("cos(60)"))
    @Test fun tangentInDegrees() = assertEquals("1", value("tan(45)"))
    @Test fun sineOf180IsZero() = assertEquals("0", value("sin(180)"))
    @Test fun tangentOf90IsUndefined() = assertNull(value("tan(90)"))
    @Test fun sineInRadians() = assertEquals("0", value("sin(π)", degrees = false))
    @Test fun naturalLog() = assertEquals("1", value("ln(e)"))
    @Test fun decimalLog() = assertEquals("3", value("log(1000)"))
    @Test fun logOfZeroIsNull() = assertNull(value("log(0)"))
    @Test fun scientificNotationForHugeNumbers() = assertEquals("1E+30", value("10^30"))
    @Test fun scientificNotationForTinyNumbers() = assertEquals("1E−10", value("10^−10"))
    @Test fun scientificNumbersCanBeReused() = assertEquals("2E+30", value("1E+30×2"))

    // --- touches de base ---
    @Test fun basicCalculation() = assertEquals("24", run("12+3*4=").expression)
    @Test fun divisionByZeroShowsError() = assertTrue(run("5/0=").error)
    @Test fun operatorReplacesPreviousOperator() = assertEquals("5×3", run("5+*3").expression)
    @Test fun minusAfterTimesIsUnary() = assertEquals("−6", run("2*-3=").expression)
    @Test fun negateEmptyNumber() = assertEquals("−5", run("5N").expression)
    @Test fun negateAfterMinusFlipsOperator() = assertEquals("5+3", run("5-3N").expression)
    @Test fun percentOfNumber() = assertEquals("10", run("200*5P=").expression)

    // --- pourcentage (comme la calculatrice de Google) ---
    @Test fun percentAlone() = assertEquals("0.5", run("50P=").expression)
    @Test fun percentKeepsSymbolInExpression() = assertEquals("100+10%", run("100+10P").expression)
    @Test fun percentAddsToLeftOperand() = assertEquals("110", run("100+10P=").expression)
    @Test fun percentSubtractsFromLeftOperand() = assertEquals("90", run("100-10P=").expression)
    @Test fun percentOfChainedSum() = assertEquals("22", run("10+10+10P=").expression)
    @Test fun percentWithTimes() = assertEquals("20", run("200*10P=").expression)
    @Test fun percentWithDivide() = assertEquals("1000", run("100/10P=").expression)
    @Test fun percentInParenthesesStaysFraction() = assertEquals("100.1", value("100+(10)%"))
    @Test fun percentFollowedByTimesStaysFraction() = assertEquals("100.2", value("100+10%×2"))
    @Test fun percentAddsInsideParentheses() = assertEquals("11", value("(10+10%)"))
    @Test fun percentOfDecimal() = assertEquals("0.075", value("7.5%"))
    @Test fun percentIgnoredAfterOperator() = assertEquals("5+", run("5+P").expression)
    @Test fun percentIgnoredOnEmpty() = assertEquals("", run("P").expression)
    @Test fun percentNotRepeated() = assertEquals("5%", run("5PP").expression)
    @Test fun percentAfterResult() = assertEquals("8%", run("7+1=P").expression)
    @Test fun percentAfterResultThenEquals() = assertEquals("0.08", run("7+1=P=").expression)
    @Test fun percentPreview() = assertEquals("110", run("100+10P").preview())
    @Test fun percentDisplay() = assertEquals("100 + 10%", formatForDisplay("100+10%"))
    @Test fun percentThenOperatorKeepsPercent() = assertEquals("10%+", run("10P+").expression)
    @Test fun percentOfPercent() = assertEquals("0.0005", value("5%%"))
    @Test fun percentThenSquare() = assertEquals("0.01", press(CalcModel(), Key.Digit('1'), Key.Digit('0'), Key.Percent, Key.Square, Key.Equals).expression)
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

    // --- touches scientifiques ---
    @Test fun parenthesesKeys() {
        val m = press(CalcModel(), Key.OpenParen, Key.Digit('2'), Key.Add, Key.Digit('3'), Key.CloseParen, Key.Multiply, Key.Digit('4'), Key.Equals)
        assertEquals("20", m.expression)
    }
    @Test fun closeParenthesisWithoutOpenIsIgnored() =
        assertEquals("2", press(CalcModel(), Key.Digit('2'), Key.CloseParen).expression)
    @Test fun functionKeyThenDigits() {
        val m = press(CalcModel(), Key.Function("sin"), Key.Digit('3'), Key.Digit('0'), Key.Equals)
        assertEquals("0.5", m.expression)
    }
    @Test fun backspaceRemovesWholeFunctionName() =
        assertEquals("2", press(CalcModel(), Key.Digit('2'), Key.Function("sin"), Key.Backspace).expression)
    @Test fun squareKey() =
        assertEquals("49", press(CalcModel(), Key.Digit('7'), Key.Square, Key.Equals).expression)
    @Test fun reciprocalKey() =
        assertEquals("0.25", press(CalcModel(), Key.Digit('4'), Key.Reciprocal, Key.Equals).expression)
    @Test fun factorialKey() =
        assertEquals("720", press(CalcModel(), Key.Digit('6'), Key.Factorial, Key.Equals).expression)
    @Test fun squareOnEmptyIsIgnored() = assertEquals("", press(CalcModel(), Key.Square).expression)
    @Test fun powerKey() =
        assertEquals("8", press(CalcModel(), Key.Digit('2'), Key.Power, Key.Digit('3'), Key.Equals).expression)
    @Test fun constantKeyAfterNumberMultiplies() =
        assertEquals("6.28318530717958", press(CalcModel(), Key.Digit('2'), Key.Constant('π'), Key.Equals).expression)
    @Test fun operatorAfterOpenParenthesisIsIgnored() =
        assertEquals("(", press(CalcModel(), Key.OpenParen, Key.Add).expression)
    @Test fun minusAfterOpenParenthesisIsAllowed() =
        assertEquals("(−", press(CalcModel(), Key.OpenParen, Key.Subtract).expression)
    @Test fun toggleAngleSwitchesUnit() {
        val m = press(CalcModel(), Key.ToggleAngle, Key.Function("sin"), Key.Constant('π'), Key.Equals)
        assertEquals("0", m.expression)
        assertTrue(!m.degrees)
    }
    @Test fun clearKeepsAngleUnit() = assertTrue(!press(CalcModel(), Key.ToggleAngle, Key.Clear).degrees)
    @Test fun scientificResultThenOperator() {
        val m = press(CalcModel(), Key.Digit('1'), Key.Digit('0'), Key.Power, Key.Digit('3'), Key.Digit('0'), Key.Equals, Key.Multiply, Key.Digit('2'), Key.Equals)
        assertEquals("2E+30", m.expression)
    }
    @Test fun incompleteFunctionShowsError() =
        assertTrue(press(CalcModel(), Key.Function("sin"), Key.Equals).error)

    // --- copie et historique ---
    @Test fun clipboardUsesCommaAndAsciiMinus() = assertEquals("-1,5", CalcModel("−1.5", evaluated = true).clipboardText())
    @Test fun clipboardUsesPreviewWhileTyping() = assertEquals("14", run("2+3*4").clipboardText())
    @Test fun clipboardIsNullOnError() = assertNull(run("5/0=").clipboardText())
    @Test fun historyCodecRoundTrip() {
        val entries = listOf(HistoryEntry("2+3×4", "14"), HistoryEntry("√(16)", "4"))
        assertEquals(entries, HistoryCodec.decode(HistoryCodec.encode(entries)))
    }
    @Test fun historyCodecEmpty() = assertEquals(emptyList<HistoryEntry>(), HistoryCodec.decode(HistoryCodec.encode(emptyList())))
}
