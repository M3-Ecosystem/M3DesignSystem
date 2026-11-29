package com.m3.calculator.converter

import java.math.BigDecimal
import java.math.MathContext

/** Les 13 convertisseurs. */
enum class UnitCategory(val label: String, val defaultFrom: String, val defaultTo: String) {
    LENGTH("Longueur", "length.m", "length.ft"),
    AREA("Surface", "area.m2", "area.ft2"),
    VOLUME("Volume", "volume.l", "volume.galUS"),
    MASS("Masse", "mass.kg", "mass.lb"),
    TEMPERATURE("Température", "temp.c", "temp.f"),
    SPEED("Vitesse", "speed.kmh", "speed.mph"),
    POWER("Puissance", "power.kw", "power.hp"),
    ENERGY("Énergie", "energy.kj", "energy.kcal"),
    PRESSURE("Pression", "pressure.bar", "pressure.psi"),
    TIME("Temps", "time.h", "time.min"),
    ANGLE("Angle", "angle.deg", "angle.rad"),
    DATA("Données", "data.GB", "data.GiB"),
    CURRENCY("Devises", "EUR", "USD")
}

enum class UnitKind { LINEAR, DBM }

/**
 * Une unité. Valeur en unité de base = [factor] × valeur + [offset]
 * (température : base = kelvin ; devises : base = euro ; [UnitKind.DBM] : décibel-milliwatt, non linéaire).
 */
data class UnitDef(
    val id: String,
    val name: String,
    val symbol: String,
    val factor: BigDecimal,
    val offset: BigDecimal = BigDecimal.ZERO,
    val kind: UnitKind = UnitKind.LINEAR
)

private val MC = MathContext(34)

private fun u(id: String, name: String, symbol: String, factor: String, offset: String = "0") =
    UnitDef(id, name, symbol, BigDecimal(factor), BigDecimal(offset))

private fun ratio(numerator: String, denominator: String): BigDecimal =
    BigDecimal(numerator).divide(BigDecimal(denominator), MC)

private fun ur(id: String, name: String, symbol: String, factor: BigDecimal, offset: BigDecimal = BigDecimal.ZERO) =
    UnitDef(id, name, symbol, factor, offset)

private val PI = BigDecimal("3.14159265358979323846264338327950288")

/**
 * Catalogue des unités de mesure (12 catégories ; les devises viennent de [CurrencyCatalog]).
 * Les facteurs sont les définitions exactes (système international, pied/livre internationaux, gallon US de 231 in³,
 * gallon impérial de 4,54609 L, calorie thermochimique, BTU international).
 */
object UnitCatalog {
    private val length = listOf(
        u("length.fm", "Femtomètre", "fm", "1E-15"),
        u("length.pm", "Picomètre", "pm", "1E-12"),
        u("length.nm", "Nanomètre", "nm", "1E-9"),
        u("length.um", "Micromètre", "µm", "1E-6"),
        u("length.mm", "Millimètre", "mm", "0.001"),
        u("length.cm", "Centimètre", "cm", "0.01"),
        u("length.dm", "Décimètre", "dm", "0.1"),
        u("length.m", "Mètre", "m", "1"),
        u("length.dam", "Décamètre", "dam", "10"),
        u("length.hm", "Hectomètre", "hm", "100"),
        u("length.km", "Kilomètre", "km", "1000"),
        u("length.in", "Pouce", "in", "0.0254"),
        u("length.ft", "Pied", "ft", "0.3048"),
        u("length.yd", "Yard", "yd", "0.9144"),
        u("length.mi", "Mille", "mi", "1609.344"),
        u("length.nmi", "Mille marin", "nmi", "1852"),
        u("length.Mm", "Mégamètre", "Mm", "1E6"),
        u("length.Gm", "Gigamètre", "Gm", "1E9"),
        u("length.Tm", "Téramètre", "Tm", "1E12"),
        u("length.Pm", "Pétamètre", "Pm", "1E15"),
        u("length.fur", "Furlong", "fur", "201.168")
    )

    private val area = listOf(
        u("area.mm2", "Millimètre carré", "mm²", "1E-6"),
        u("area.cm2", "Centimètre carré", "cm²", "0.0001"),
        u("area.dm2", "Décimètre carré", "dm²", "0.01"),
        u("area.m2", "Mètre carré", "m²", "1"),
        u("area.dam2", "Décamètre carré", "dam²", "100"),
        u("area.hm2", "Hectomètre carré", "hm²", "10000"),
        u("area.km2", "Kilomètre carré", "km²", "1000000"),
        u("area.ha", "Hectare", "ha", "10000"),
        u("area.mi2", "Mille carré", "mi²", "2589988.110336"),
        u("area.ac", "Acre", "ac", "4046.8564224"),
        u("area.in2", "Pouce carré", "in²", "0.00064516"),
        u("area.ft2", "Pied carré", "ft²", "0.09290304"),
        u("area.yd2", "Yard carré", "yd²", "0.83612736"),
        u("area.nmi2", "Mille marin carré", "nmi²", "3429904"),
        u("area.dunam", "Dounam", "dunam", "1000"),
        ur("area.tsubo", "Tsubo", "tsubo", ratio("400", "121")),
        ur("area.pyeong", "Pyeong", "pyeong", ratio("400", "121")),
        u("area.cuerda", "Cuerda", "cuerda", "3930.395625"),
        u("area.Mm2", "Mégamètre carré", "Mm²", "1E12"),
        u("area.Gm2", "Gigamètre carré", "Gm²", "1E18"),
        u("area.Tm2", "Téramètre carré", "Tm²", "1E24"),
        u("area.Pm2", "Pétamètre carré", "Pm²", "1E30")
    )

    // base : litre
    private val cubicInch = BigDecimal("0.016387064")
    private val galUS = cubicInch.multiply(BigDecimal(231))
    private val flozUS = galUS.divide(BigDecimal(128), MC)
    private val flozUK = BigDecimal("0.0284130625")

    private val volume = listOf(
        u("volume.ul", "Microlitre", "µL", "0.000001"),
        u("volume.drop", "Goutte", "goutte", "0.00005"),
        u("volume.ml", "Millilitre", "mL", "0.001"),
        u("volume.cm3", "Centimètre cube", "cm³", "0.001"),
        u("volume.dl", "Décilitre", "dL", "0.1"),
        u("volume.l", "Litre", "L", "1"),
        u("volume.m3", "Mètre cube", "m³", "1000"),
        ur("volume.cupUS", "Tasse (US)", "tasse US", galUS.divide(BigDecimal(16), MC)),
        u("volume.cupUK", "Tasse (UK)", "tasse UK", "0.284130625"),
        ur("volume.pintUS", "Pinte (US)", "pt US", galUS.divide(BigDecimal(8), MC)),
        u("volume.pintUK", "Pinte (UK)", "pt UK", "0.56826125"),
        ur("volume.quartUS", "Quart (US)", "qt US", galUS.divide(BigDecimal(4), MC)),
        u("volume.quartUK", "Quart (UK)", "qt UK", "1.1365225"),
        ur("volume.galUS", "Gallon (US)", "gal US", galUS),
        u("volume.galUK", "Gallon (UK)", "gal UK", "4.54609"),
        ur("volume.barrelDry", "Baril sec (US)", "baril sec", cubicInch.multiply(BigDecimal(7056))),
        ur("volume.barrelLiquid", "Baril liquide (US)", "baril liq.", galUS.multiply(BigDecimal("31.5"))),
        ur("volume.barrelFed", "Baril fédéral (US)", "baril féd.", galUS.multiply(BigDecimal(31))),
        ur("volume.barrelOil", "Baril de pétrole (US)", "baril pétrole", galUS.multiply(BigDecimal(42))),
        u("volume.barrelUK", "Baril (UK)", "baril UK", "163.65924"),
        ur("volume.in3", "Pouce cube", "in³", cubicInch),
        u("volume.ft3", "Pied cube", "ft³", "28.316846592"),
        u("volume.yd3", "Yard cube", "yd³", "764.554857984"),
        ur("volume.tspUS", "Cuillère à café (US)", "c. à c. US", flozUS.divide(BigDecimal(6), MC)),
        ur("volume.tspUK", "Cuillère à café (UK)", "c. à c. UK", flozUK.divide(BigDecimal("4.8"), MC)),
        ur("volume.tbspUS", "Cuillère à soupe (US)", "c. à s. US", flozUS.divide(BigDecimal(2), MC)),
        ur("volume.tbspUK", "Cuillère à soupe (UK)", "c. à s. UK", flozUK.multiply(BigDecimal("0.625"))),
        ur("volume.flozUS", "Once liquide (US)", "fl oz US", flozUS),
        ur("volume.flozUK", "Once liquide (UK)", "fl oz UK", flozUK)
    )

    // base : kilogramme
    private val mass = listOf(
        u("mass.fg", "Femtogramme", "fg", "1E-18"),
        u("mass.pg", "Picogramme", "pg", "1E-15"),
        u("mass.ng", "Nanogramme", "ng", "1E-12"),
        u("mass.ug", "Microgramme", "µg", "1E-9"),
        u("mass.ct", "Carat", "ct", "0.0002"),
        u("mass.mg", "Milligramme", "mg", "0.000001"),
        u("mass.cg", "Centigramme", "cg", "0.00001"),
        u("mass.dg", "Décigramme", "dg", "0.0001"),
        u("mass.g", "Gramme", "g", "0.001"),
        u("mass.dag", "Décagramme", "dag", "0.01"),
        u("mass.hg", "Hectogramme", "hg", "0.1"),
        u("mass.kg", "Kilogramme", "kg", "1"),
        ur("mass.N", "Newton (poids sur Terre)", "N", ratio("1", "9.80665")),
        u("mass.t", "Tonne", "t", "1000"),
        u("mass.oz", "Once", "oz", "0.028349523125"),
        u("mass.lb", "Livre", "lb", "0.45359237"),
        u("mass.st", "Stone", "st", "6.35029318"),
        u("mass.tonUS", "Tonne courte (US)", "ton US", "907.18474"),
        u("mass.tonUK", "Tonne longue (UK)", "ton UK", "1016.0469088"),
        u("mass.catty", "Catty (Hong Kong)", "catty", "0.60478982"),
        u("mass.gr", "Grain", "gr", "0.00006479891"),
        u("mass.Gg", "Gigagramme", "Gg", "1E6"),
        u("mass.Tg", "Téragramme", "Tg", "1E9"),
        u("mass.Pg", "Pétagramme", "Pg", "1E12")
    )

    // base : kelvin
    private val temperature = buildList {
        add(u("temp.c", "Celsius", "°C", "1", "273.15"))
        add(ur("temp.f", "Fahrenheit", "°F", ratio("5", "9"), BigDecimal("459.67").multiply(ratio("5", "9"), MC)))
        add(u("temp.k", "Kelvin", "K", "1"))
        add(ur("temp.r", "Rankine", "°R", ratio("5", "9")))
        add(ur("temp.de", "Delisle", "°De", ratio("-2", "3"), BigDecimal("373.15")))
        add(ur("temp.n", "Newton", "°N", ratio("100", "33"), BigDecimal("273.15")))
        add(ur("temp.re", "Réaumur", "°Ré", ratio("5", "4"), BigDecimal("273.15")))
        add(ur("temp.ro", "Rømer", "°Rø", ratio("40", "21"), BigDecimal("273.15").subtract(BigDecimal("7.5").multiply(ratio("40", "21"), MC), MC)))
        add(u("temp.yK", "Yoctokelvin", "yK", "1E-24"))
        add(u("temp.aK", "Attokelvin", "aK", "1E-18"))
        add(u("temp.fK", "Femtokelvin", "fK", "1E-15"))
        add(u("temp.pK", "Picokelvin", "pK", "1E-12"))
        add(u("temp.nK", "Nanokelvin", "nK", "1E-9"))
        add(u("temp.uK", "Microkelvin", "µK", "1E-6"))
        add(u("temp.mK", "Millikelvin", "mK", "0.001"))
        add(u("temp.kK", "Kilokelvin", "kK", "1E3"))
        add(u("temp.MK", "Mégakelvin", "MK", "1E6"))
        add(u("temp.GK", "Gigakelvin", "GK", "1E9"))
        add(u("temp.TK", "Térakelvin", "TK", "1E12"))
        add(u("temp.PK", "Pétakelvin", "PK", "1E15"))
        add(u("temp.EK", "Exakelvin", "EK", "1E18"))
        add(u("temp.ZK", "Zettakelvin", "ZK", "1E21"))
        add(u("temp.YK", "Yottakelvin", "YK", "1E24"))
    }

    // base : mètre par seconde
    private val speed = listOf(
        u("speed.cms", "Centimètre par seconde", "cm/s", "0.01"),
        u("speed.ms", "Mètre par seconde", "m/s", "1"),
        ur("speed.kmh", "Kilomètre par heure", "km/h", ratio("5", "18")),
        u("speed.mph", "Mille par heure", "mph", "0.44704"),
        ur("speed.kn", "Nœud", "nœud", ratio("1852", "3600")),
        u("speed.fts", "Pied par seconde", "ft/s", "0.3048"),
        ur("speed.ftmin", "Pied par minute", "ft/min", ratio("0.3048", "60")),
        u("speed.ins", "Pouce par seconde", "in/s", "0.0254"),
        u("speed.mach", "Mach (343 m/s)", "Mach", "343"),
        ur("speed.furfn", "Furlong par quinzaine", "fur/qz", ratio("201.168", "1209600")),
        ur("speed.bubnoff", "Bubnoff (1 µm par an)", "B", ratio("0.000001", "31557600")),
        u("speed.c", "Unité naturelle (vitesse de la lumière)", "c", "299792458")
    )

    // base : watt
    private val power = listOf(
        u("power.w", "Watt", "W", "1"),
        u("power.kw", "Kilowatt", "kW", "1000"),
        u("power.hp", "Cheval-vapeur (hp)", "hp", "745.69987158227022"),
        u("power.ergs", "Erg par seconde", "erg/s", "1E-7"),
        ur("power.ftlbfmin", "Pied-livre par minute", "ft·lbf/min", ratio("1.3558179483314004", "60")),
        UnitDef("power.dbm", "Décibel-milliwatt", "dBm", BigDecimal.ONE, kind = UnitKind.DBM),
        ur("power.calh", "Calorie par heure", "cal/h", ratio("4.184", "3600")),
        ur("power.btuh", "BTU par heure", "BTU/h", ratio("1055.05585262", "3600")),
        ur("power.tr", "Tonne de réfrigération", "TR", ratio("1055.05585262", "3600").multiply(BigDecimal(12000), MC))
    )

    // base : joule
    private val energy = listOf(
        u("energy.ev", "Électronvolt", "eV", "1.602176634E-19"),
        u("energy.j", "Joule", "J", "1"),
        u("energy.kj", "Kilojoule", "kJ", "1000"),
        u("energy.erg", "Erg", "erg", "1E-7"),
        u("energy.cal", "Calorie", "cal", "4.184"),
        u("energy.btu", "BTU", "BTU", "1055.05585262"),
        u("energy.kwh", "Kilowattheure", "kWh", "3600000"),
        u("energy.kcal", "Kilocalorie", "kcal", "4184"),
        u("energy.ftlbf", "Pied-livre", "ft·lbf", "1.3558179483314004")
    )

    // base : pascal
    private val psi = BigDecimal("4.4482216152605").divide(BigDecimal("0.00064516"), MC)
    private val pressure = listOf(
        u("pressure.atm", "Atmosphère", "atm", "101325"),
        ur("pressure.torr", "Torr", "Torr", ratio("101325", "760")),
        u("pressure.pa", "Pascal", "Pa", "1"),
        u("pressure.kpa", "Kilopascal", "kPa", "1000"),
        ur("pressure.ksi", "Kip par pouce carré", "ksi", psi.multiply(BigDecimal(1000), MC)),
        ur("pressure.psi", "Livre par pouce carré", "psi", psi),
        u("pressure.fsw", "Pied d'eau de mer (15 °C)", "fsw", "3064.306"),
        u("pressure.bar", "Bar", "bar", "100000"),
        u("pressure.kgfcm2", "Kilogramme par cm²", "kgf/cm²", "98066.5"),
        u("pressure.barye", "Barye", "Ba", "0.1"),
        u("pressure.sthene", "Sthène par m² (pièze)", "sn/m²", "1000"),
        u("pressure.mmhg", "Millimètre de mercure", "mmHg", "133.322387415")
    )

    // base : seconde (année de 365 jours)
    private val time = listOf(
        u("time.ns", "Nanoseconde", "ns", "1E-9"),
        u("time.us", "Microseconde", "µs", "0.000001"),
        u("time.ms", "Milliseconde", "ms", "0.001"),
        u("time.jiffy", "Jiffy", "jiffy", "0.01"),
        u("time.s", "Seconde", "s", "1"),
        u("time.min", "Minute", "min", "60"),
        u("time.h", "Heure", "h", "3600"),
        u("time.d", "Jour", "j", "86400"),
        u("time.wk", "Semaine", "sem", "604800"),
        u("time.fortnight", "Quinzaine", "quinz.", "1209600"),
        u("time.mo", "Mois (1/12 d'année)", "mois", "2628000"),
        u("time.yr", "Année (365 jours)", "an", "31536000"),
        u("time.dec", "Décennie", "déc.", "315360000"),
        u("time.cent", "Siècle", "siècle", "3153600000"),
        u("time.mill", "Millénaire", "millénaire", "31536000000"),
        u("time.galactic", "Année galactique (230 millions d'ans)", "AG", "7253280000000000")
    )

    // base : radian
    private val angle = listOf(
        ur("angle.deg", "Degré", "°", PI.divide(BigDecimal(180), MC)),
        u("angle.rad", "Radian", "rad", "1"),
        ur("angle.grad", "Grade", "gon", PI.divide(BigDecimal(200), MC)),
        ur("angle.turn", "Tour", "tr", PI.multiply(BigDecimal(2), MC)),
        u("angle.mrad", "Milliradian", "mrad", "0.001"),
        ur("angle.arcmin", "Minute d'arc", "′", PI.divide(BigDecimal(10800), MC)),
        ur("angle.arcsec", "Seconde d'arc", "″", PI.divide(BigDecimal(648000), MC))
    )

    // base : bit
    private val data = buildList {
        add(u("data.bit", "Bit", "bit", "1"))
        add(u("data.nibble", "Quartet (4 bits)", "quartet", "4"))
        add(u("data.crumb", "Dibit (2 bits)", "dibit", "2"))
        add(u("data.B", "Octet", "o", "8"))
        val prefixes = listOf(
            Triple("k", "Kilo", "Kibi"), Triple("M", "Méga", "Mébi"), Triple("G", "Giga", "Gibi"),
            Triple("T", "Téra", "Tébi"), Triple("P", "Péta", "Pébi"), Triple("E", "Exa", "Exbi"),
            Triple("Z", "Zetta", "Zébi"), Triple("Y", "Yotta", "Yobi")
        )
        val bits = mutableListOf<UnitDef>()
        val bytes = mutableListOf<UnitDef>()
        prefixes.forEachIndexed { i, (sym, decimal, binary) ->
            val decimalFactor = BigDecimal.TEN.pow(3 * (i + 1))
            val binaryFactor = BigDecimal(2).pow(10 * (i + 1))
            val binSymbol = if (sym == "k") "Ki" else sym + "i"
            bits += ur("data.${sym}bit", decimal.lowercase().replaceFirstChar { it.uppercase() } + "bit", "${sym}bit", decimalFactor)
            bits += ur("data.${binSymbol}bit", binary + "bit", "${binSymbol}bit", binaryFactor)
            bytes += ur("data.${sym}B", "$decimal-octet", "${sym}o", decimalFactor.multiply(BigDecimal(8)))
            bytes += ur("data.${binSymbol}B", binary.lowercase().replaceFirstChar { it.uppercase() } + "octet", "${binSymbol}o", binaryFactor.multiply(BigDecimal(8)))
        }
        addAll(bits)
        addAll(bytes)
    }

    private val all: Map<UnitCategory, List<UnitDef>> = mapOf(
        UnitCategory.LENGTH to length,
        UnitCategory.AREA to area,
        UnitCategory.VOLUME to volume,
        UnitCategory.MASS to mass,
        UnitCategory.TEMPERATURE to temperature,
        UnitCategory.SPEED to speed,
        UnitCategory.POWER to power,
        UnitCategory.ENERGY to energy,
        UnitCategory.PRESSURE to pressure,
        UnitCategory.TIME to time,
        UnitCategory.ANGLE to angle,
        UnitCategory.DATA to data
    )

    /** Unités d'une catégorie de mesure (vide pour [UnitCategory.CURRENCY], voir [CurrencyCatalog]). */
    fun units(category: UnitCategory): List<UnitDef> = all[category].orEmpty()
}
