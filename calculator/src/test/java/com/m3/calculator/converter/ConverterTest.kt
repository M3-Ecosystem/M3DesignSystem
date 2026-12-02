package com.m3.calculator.converter

import java.math.BigDecimal
import java.math.MathContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConverterTest {
    private fun unit(id: String): UnitDef {
        val category = UnitCategory.values().first { it != UnitCategory.CURRENCY && UnitCatalog.units(it).any { u -> u.id == id } }
        return UnitCatalog.units(category).first { it.id == id }
    }

    private fun conv(value: String, from: String, to: String): String =
        UnitConverter.format(UnitConverter.convert(BigDecimal(value), unit(from), unit(to))).replace(',', '.')

    @Test fun thirteenCategories() = assertEquals(13, UnitCategory.values().size)
    @Test fun twelveMeasurementCategoriesHaveUnits() =
        assertTrue(UnitCategory.values().filter { it != UnitCategory.CURRENCY }.all { UnitCatalog.units(it).isNotEmpty() })

    @Test fun unitCountsMatchTheReference() {
        assertEquals(21, UnitCatalog.units(UnitCategory.LENGTH).size)
        assertEquals(22, UnitCatalog.units(UnitCategory.AREA).size)
        assertEquals(29, UnitCatalog.units(UnitCategory.VOLUME).size)
        assertEquals(24, UnitCatalog.units(UnitCategory.MASS).size)
        assertEquals(23, UnitCatalog.units(UnitCategory.TEMPERATURE).size)
        assertEquals(12, UnitCatalog.units(UnitCategory.SPEED).size)
        assertEquals(9, UnitCatalog.units(UnitCategory.POWER).size)
        assertEquals(9, UnitCatalog.units(UnitCategory.ENERGY).size)
        assertEquals(12, UnitCatalog.units(UnitCategory.PRESSURE).size)
        assertEquals(16, UnitCatalog.units(UnitCategory.TIME).size)
        assertEquals(7, UnitCatalog.units(UnitCategory.ANGLE).size)
        assertEquals(36, UnitCatalog.units(UnitCategory.DATA).size)
    }

    @Test fun idsAreUniqueInEveryCategory() {
        for (c in UnitCategory.values().filter { it != UnitCategory.CURRENCY }) {
            val ids = UnitCatalog.units(c).map { it.id }
            assertEquals("doublons dans $c", ids.size, ids.toSet().size)
        }
    }

    @Test fun defaultUnitsExist() {
        for (c in UnitCategory.values().filter { it != UnitCategory.CURRENCY }) {
            val ids = UnitCatalog.units(c).map { it.id }
            assertTrue("${c.defaultFrom} absent", c.defaultFrom in ids)
            assertTrue("${c.defaultTo} absent", c.defaultTo in ids)
        }
    }

    // --- valeurs de référence ---
    @Test fun mileToMetres() = assertEquals("1609.344", conv("1", "length.mi", "length.m"))
    @Test fun footToInches() = assertEquals("12", conv("1", "length.ft", "length.in"))
    @Test fun kilometreToNanometre() = assertEquals("1000000000000", conv("1", "length.km", "length.nm"))
    @Test fun hugeResultsUseScientificNotation() = assertEquals("1E+18", conv("1", "length.km", "length.fm"))
    @Test fun acreToSquareMetres() = assertEquals("4046.8564224", conv("1", "area.ac", "area.m2"))
    @Test fun hectareToSquareKilometre() = assertEquals("0.01", conv("1", "area.ha", "area.km2"))
    @Test fun usGallonToLitres() = assertEquals("3.785411784", conv("1", "volume.galUS", "volume.l"))
    @Test fun usGallonToCups() = assertEquals("16", conv("1", "volume.galUS", "volume.cupUS"))
    @Test fun imperialGallonToLitres() = assertEquals("4.54609", conv("1", "volume.galUK", "volume.l"))
    @Test fun oilBarrelToUsGallons() = assertEquals("42", conv("1", "volume.barrelOil", "volume.galUS"))
    @Test fun poundToGrams() = assertEquals("453.59237", conv("1", "mass.lb", "mass.g"))
    @Test fun newtonOnEarth() = assertEquals("1", conv("9.80665", "mass.N", "mass.kg"))
    @Test fun celsiusToFahrenheit() = assertEquals("212", conv("100", "temp.c", "temp.f"))
    @Test fun absoluteZero() = assertEquals("−273.15", conv("0", "temp.k", "temp.c").replace("-", "−"))
    @Test fun fahrenheitMinus40() = assertEquals("−40", conv("-40", "temp.f", "temp.c").replace("-", "−"))
    @Test fun boilingPointOnRankine() = assertEquals("671.67", conv("100", "temp.c", "temp.r"))
    @Test fun boilingPointOnDelisle() = assertEquals("0", conv("100", "temp.c", "temp.de"))
    @Test fun freezingPointOnDelisle() = assertEquals("150", conv("0", "temp.c", "temp.de"))
    @Test fun boilingPointOnNewton() = assertEquals("33", conv("100", "temp.c", "temp.n"))
    @Test fun boilingPointOnReaumur() = assertEquals("80", conv("100", "temp.c", "temp.re"))
    @Test fun boilingPointOnRomer() = assertEquals("60", conv("100", "temp.c", "temp.ro"))
    @Test fun kilometresPerHourToMetresPerSecond() = assertEquals("10", conv("36", "speed.kmh", "speed.ms"))
    @Test fun knotToKilometresPerHour() = assertEquals("1.852", conv("1", "speed.kn", "speed.kmh"))
    @Test fun lightSpeed() = assertEquals("299792458", conv("1", "speed.c", "speed.ms"))
    @Test fun kilowattToWatts() = assertEquals("1000", conv("1", "power.kw", "power.w"))
    @Test fun zeroDbmIsOneMilliwatt() = assertEquals("0.001", conv("0", "power.dbm", "power.w"))
    @Test fun thirtyDbmIsOneWatt() = assertEquals("1", conv("30", "power.dbm", "power.w"))
    @Test fun oneWattIsThirtyDbm() = assertEquals("30", conv("1", "power.w", "power.dbm"))
    @Test fun noDbmForZeroWatts() = assertNull(UnitConverter.convert(BigDecimal.ZERO, unit("power.w"), unit("power.dbm")))
    @Test fun kilowattHourToJoules() = assertEquals("3600000", conv("1", "energy.kwh", "energy.j"))
    @Test fun kilocalorieToCalories() = assertEquals("1000", conv("1", "energy.kcal", "energy.cal"))
    @Test fun atmosphereToPascals() = assertEquals("101.325", conv("1", "pressure.atm", "pressure.kpa"))
    @Test fun atmosphereToTorr() = assertEquals("760", conv("1", "pressure.atm", "pressure.torr"))
    @Test fun barToKilopascals() = assertEquals("100", conv("1", "pressure.bar", "pressure.kpa"))
    @Test fun psiToKilopascals() = assertEquals("6.89475729316836", conv("1", "pressure.psi", "pressure.kpa"))
    @Test fun dayToHours() = assertEquals("24", conv("1", "time.d", "time.h"))
    @Test fun yearToDays() = assertEquals("365", conv("1", "time.yr", "time.d"))
    @Test fun galacticYearInYears() = assertEquals("230000000", conv("1", "time.galactic", "time.yr"))
    @Test fun turnToDegrees() = assertEquals("360", conv("1", "angle.turn", "angle.deg"))
    @Test fun straightAngleInGrades() = assertEquals("200", conv("180", "angle.deg", "angle.grad"))
    @Test fun degreeToArcminutes() = assertEquals("60", conv("1", "angle.deg", "angle.arcmin"))
    @Test fun mebibyteToBytes() = assertEquals("1048576", conv("1", "data.MiB", "data.B"))
    @Test fun gigabyteToMegabytes() = assertEquals("1000", conv("1", "data.GB", "data.MB"))
    @Test fun byteToBits() = assertEquals("8", conv("1", "data.B", "data.bit"))
    @Test fun gibibyteToGigabytes() = assertEquals("1.073741824", conv("1", "data.GiB", "data.GB"))

    @Test fun sameUnitReturnsTheSameValue() =
        assertEquals(BigDecimal("42.5"), UnitConverter.convert(BigDecimal("42.5"), unit("length.m"), unit("length.m")))

    /** Aller-retour pour toutes les paires d'unités de toutes les catégories : on doit retrouver la valeur de départ. */
    @Test fun roundTripForEveryPair() {
        val start = BigDecimal("123.456")
        for (c in UnitCategory.values().filter { it != UnitCategory.CURRENCY }) {
            val units = UnitCatalog.units(c)
            for (a in units) for (b in units) {
                val there = UnitConverter.convert(start, a, b) ?: continue
                val back = UnitConverter.convert(there, b, a) ?: continue
                val relative = back.subtract(start).abs().divide(start, MathContext(20))
                assertTrue("${a.id} → ${b.id} : écart $relative", relative < BigDecimal("1E-9"))
            }
        }
    }

    // --- saisie ---
    @Test fun inputBuildsADecimalNumber() =
        assertEquals("12,5", NumberInput().digit('1').digit('2').dot().digit('5').display())
    @Test fun inputIgnoresASecondDot() = assertEquals("1,5", NumberInput().digit('1').dot().digit('5').dot().display())
    @Test fun inputStartsWithZeroBeforeDot() = assertEquals("0,", NumberInput().dot().display())
    @Test fun inputNegate() = assertEquals("-3".replace("-", "−"), NumberInput().digit('3').negate().text)
    @Test fun inputNegateTwiceRestores() = assertEquals("3", NumberInput().digit('3').negate().negate().text)
    @Test fun inputBackspace() = assertEquals("1", NumberInput().digit('1').digit('2').backspace().text)
    @Test fun inputEmptyDisplaysZero() = assertEquals("0", NumberInput().display())
    @Test fun inputEmptyValueIsZero() = assertEquals(BigDecimal.ZERO, NumberInput().value())
    @Test fun inputLeadingZeroIsReplaced() = assertEquals("7", NumberInput().digit('0').digit('7').text)
    @Test fun inputValueParsesNegative() = assertEquals(BigDecimal("-2.5"), NumberInput().negate().digit('2').dot().digit('5').value())
    @Test fun inputIsLimitedTo15Digits() = assertEquals(15, (1..20).fold(NumberInput()) { n, _ -> n.digit('9') }.text.length)

    // --- formatage ---
    @Test fun shortFormatKeepsSixDigits() = assertEquals("3,28084", UnitConverter.formatShort(BigDecimal("3.280839895")))
    @Test fun nullResultShowsDash() = assertEquals("—", UnitConverter.format(null))

    // --- montants en devises ---
    @Test fun moneyRoundsToTwoDecimals() = assertEquals("12,35", UnitConverter.formatMoney(BigDecimal("12.3456")))
    @Test fun moneyRoundsHalfUp() = assertEquals("2,68", UnitConverter.formatMoney(BigDecimal("2.675")))
    @Test fun moneyKeepsTwoDecimalsOnWholeNumbers() = assertEquals("100,00", UnitConverter.formatMoney(BigDecimal("100")))
    @Test fun moneyRoundsUp() = assertEquals("2,00", UnitConverter.formatMoney(BigDecimal("1.999")))
    @Test fun moneyKeepsSmallAmountsReadable() = assertEquals("0,006123", UnitConverter.formatMoney(BigDecimal("0.0061234")))
    @Test fun moneySmallAmountDropsTrailingZeros() = assertEquals("0,5", UnitConverter.formatMoney(BigDecimal("0.5000")))
    @Test fun moneyNegative() = assertEquals("\u22123,25", UnitConverter.formatMoney(BigDecimal("-3.249")))
    @Test fun moneyNegativeGroupsThousands() = assertEquals("\u22121${nbsp}234,57", UnitConverter.group(UnitConverter.formatMoney(BigDecimal("-1234.567"))))
    @Test fun moneyZero() = assertEquals("0", UnitConverter.formatMoney(BigDecimal.ZERO))
    @Test fun moneyNullShowsDash() = assertEquals("—", UnitConverter.formatMoney(null))
    @Test fun moneyHugeKeepsGeneralFormat() = assertEquals(UnitConverter.format(BigDecimal("2E16")), UnitConverter.formatMoney(BigDecimal("2E16")))
    @Test fun moneyGroupsThousands() = assertEquals("1${nbsp}234${nbsp}567,89", UnitConverter.group(UnitConverter.formatMoney(BigDecimal("1234567.891"))))

    // --- séparation des milliers ---
    private val nbsp = "\u00A0"
    @Test fun groupSeparatesThousands() = assertEquals("2${nbsp}396${nbsp}629,2926739", UnitConverter.group("2396629,2926739"))
    @Test fun groupLeavesSmallNumbers() = assertEquals("999", UnitConverter.group("999"))
    @Test fun groupFourDigits() = assertEquals("1${nbsp}000", UnitConverter.group("1000"))
    @Test fun groupKeepsTheDecimalPartIntact() = assertEquals("0,5", UnitConverter.group("0,5"))
    @Test fun groupHandlesNegativeNumbers() = assertEquals("−1${nbsp}234${nbsp}567,5", UnitConverter.group("−1234567,5"))
    @Test fun groupIgnoresScientificNotation() = assertEquals("1E+18", UnitConverter.group("1E+18"))
    @Test fun groupIgnoresTheDash() = assertEquals("—", UnitConverter.group("—"))
    @Test fun groupWorksWhileTypingTheComma() = assertEquals("1${nbsp}234,", UnitConverter.group("1234,"))
    @Test fun inputDisplayGroupsOnlyWhenAsked() {
        val input = "40000".fold(NumberInput()) { n, c -> n.digit(c) }
        assertEquals("40000", input.display())
        assertEquals("40${nbsp}000", input.display(grouped = true))
    }

    // --- devises ---
    private val sample = """{"date":"2025-01-15","eur":{"usd":1.08,"gbp":0.84,"xof":655.957,"jpy":160.5,"btc":0.00001}}"""

    @Test fun parsesRates() {
        val rates = CurrencyCatalog.parse(sample)!!
        assertEquals("2025-01-15", rates.date)
        assertEquals(BigDecimal("655.957"), rates.perEuro["XOF"])
        assertEquals(BigDecimal.ONE, rates.perEuro["EUR"])
    }

    @Test fun rejectsUnknownFormat() = assertNull(CurrencyCatalog.parse("""{"error":"nope"}"""))
    @Test fun rejectsEmptyRates() = assertNull(CurrencyCatalog.parse("""{"date":"2025-01-15","eur":{}}"""))

    @Test fun onlyKnownCurrenciesAreOffered() {
        val units = CurrencyCatalog.units(CurrencyCatalog.parse(sample)!!)
        assertEquals(listOf("EUR", "USD", "GBP", "JPY", "XOF"), units.map { it.id })
    }

    @Test fun euroToDollar() {
        val units = CurrencyCatalog.units(CurrencyCatalog.parse(sample)!!).associateBy { it.id }
        val result = UnitConverter.convert(BigDecimal(100), units.getValue("EUR"), units.getValue("USD"))
        assertEquals("108", UnitConverter.format(result))
    }

    @Test fun dollarToFrancCfa() {
        val units = CurrencyCatalog.units(CurrencyCatalog.parse(sample)!!).associateBy { it.id }
        val result = UnitConverter.convert(BigDecimal(108), units.getValue("USD"), units.getValue("XOF"))
        assertEquals("65595,7", UnitConverter.format(result))
    }

    @Test fun ratesSurviveEncodingRoundTrip() {
        val rates = CurrencyCatalog.parse(sample)!!
        assertEquals(rates, CurrencyCatalog.decode(CurrencyCatalog.encode(rates)))
    }

    @Test fun garbageCacheIsRejected() = assertNull(CurrencyCatalog.decode("n'importe quoi"))
}
