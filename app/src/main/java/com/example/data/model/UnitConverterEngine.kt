package com.example.data.model

import java.math.BigInteger
import java.util.Locale

enum class ConverterCategory(
    val title: String,
    val subtitle: String?,
    val groupIndex: Int
) {
    CURRENCY("Currency", "Check exchange rates and convert currencies.", 0),
    LENGTH("Length", null, 1),
    AREA("Area", null, 1),
    VOLUME("Volume", null, 1),
    WEIGHT("Weight", null, 1),
    TEMPERATURE("Temperature", null, 2),
    SPEED("Speed", null, 2),
    PRESSURE("Pressure", null, 2),
    POWER("Power", null, 2),
    NUMBER_SYSTEM("Number system", "Convert between binary, octal, decimal, and hexadecimal.", 3)
}

data class UnitOption(
    val id: String,
    val label: String,
    val symbol: String,
    val toBaseFactor: Double = 1.0, // Factor to convert 1 unit -> category base unit (SI)
    val radix: Int = 10
)

/**
 * Pure conversion engine covering Length, Area, Volume, Weight, Temperature, Speed,
 * Pressure, Power, and Number Systems (Binary, Octal, Decimal, Hexadecimal).
 */
object UnitConverterEngine {

    private val lengthUnits = listOf(
        UnitOption("km", "Kilometer", "km", 1000.0),
        UnitOption("m", "Meter", "m", 1.0),
        UnitOption("cm", "Centimeter", "cm", 0.01),
        UnitOption("mm", "Millimeter", "mm", 0.001),
        UnitOption("mi", "Mile", "mi", 1609.344),
        UnitOption("yd", "Yard", "yd", 0.9144),
        UnitOption("ft", "Foot", "ft", 0.3048),
        UnitOption("in", "Inch", "in", 0.0254),
        UnitOption("nmi", "Nautical Mile", "nmi", 1852.0)
    )

    private val areaUnits = listOf(
        UnitOption("sqm", "Square Meter", "m²", 1.0),
        UnitOption("sqkm", "Square Kilometer", "km²", 1_000_000.0),
        UnitOption("ha", "Hectare", "ha", 10_000.0),
        UnitOption("acre", "Acre", "ac", 4046.8564224),
        UnitOption("sqft", "Square Foot", "ft²", 0.09290304),
        UnitOption("sqyd", "Square Yard", "yd²", 0.83612736),
        UnitOption("sqmi", "Square Mile", "mi²", 2_589_988.110336)
    )

    private val volumeUnits = listOf(
        UnitOption("l", "Liter", "L", 1.0),
        UnitOption("ml", "Milliliter", "mL", 0.001),
        UnitOption("m3", "Cubic Meter", "m³", 1000.0),
        UnitOption("gal_us", "Gallon (US)", "gal", 3.785411784),
        UnitOption("gal_uk", "Gallon (UK)", "imp gal", 4.54609),
        UnitOption("floz", "Fluid Ounce (US)", "fl oz", 0.0295735296),
        UnitOption("cup", "Cup (US)", "cup", 0.2365882365),
        UnitOption("pt", "Pint (US)", "pt", 0.473176473)
    )

    private val weightUnits = listOf(
        UnitOption("kg", "Kilogram", "kg", 1.0),
        UnitOption("g", "Gram", "g", 0.001),
        UnitOption("mg", "Milligram", "mg", 0.000001),
        UnitOption("lb", "Pound", "lb", 0.45359237),
        UnitOption("oz", "Ounce", "oz", 0.028349523125),
        UnitOption("t", "Metric Tonne", "t", 1000.0),
        UnitOption("st", "Stone", "st", 6.35029318)
    )

    private val temperatureUnits = listOf(
        UnitOption("c", "Celsius", "°C"),
        UnitOption("f", "Fahrenheit", "°F"),
        UnitOption("k", "Kelvin", "K")
    )

    private val speedUnits = listOf(
        UnitOption("kmh", "Kilometers / hour", "km/h", 1.0 / 3.6),
        UnitOption("mph", "Miles / hour", "mph", 0.44704),
        UnitOption("ms", "Meters / second", "m/s", 1.0),
        UnitOption("kt", "Knots (Aviation)", "kt", 0.5144444444),
        UnitOption("mach", "Mach (Std Air)", "M", 340.29)
    )

    private val pressureUnits = listOf(
        UnitOption("kpa", "Kilopascal", "kPa", 1000.0),
        UnitOption("pa", "Pascal", "Pa", 1.0),
        UnitOption("bar", "Bar", "bar", 100_000.0),
        UnitOption("hpa", "Hectopascal / mb", "hPa", 100.0),
        UnitOption("psi", "PSI", "psi", 6894.757293168),
        UnitOption("atm", "Atmosphere", "atm", 101_325.0),
        UnitOption("mmhg", "mmHg / Torr", "mmHg", 133.322387415)
    )

    private val powerUnits = listOf(
        UnitOption("w", "Watt", "W", 1.0),
        UnitOption("kw", "Kilowatt", "kW", 1000.0),
        UnitOption("mw", "Megawatt", "MW", 1_000_000.0),
        UnitOption("hp", "Horsepower (Mech)", "hp", 745.69987158),
        UnitOption("btuh", "BTU / hour", "BTU/h", 0.29307107)
    )

    private val numberSystemUnits = listOf(
        UnitOption("dec", "Decimal (Base 10)", "DEC", radix = 10),
        UnitOption("bin", "Binary (Base 2)", "BIN", radix = 2),
        UnitOption("oct", "Octal (Base 8)", "OCT", radix = 8),
        UnitOption("hex", "Hexadecimal (Base 16)", "HEX", radix = 16)
    )

    fun unitsFor(category: ConverterCategory): List<UnitOption> = when (category) {
        ConverterCategory.CURRENCY -> emptyList()
        ConverterCategory.LENGTH -> lengthUnits
        ConverterCategory.AREA -> areaUnits
        ConverterCategory.VOLUME -> volumeUnits
        ConverterCategory.WEIGHT -> weightUnits
        ConverterCategory.TEMPERATURE -> temperatureUnits
        ConverterCategory.SPEED -> speedUnits
        ConverterCategory.PRESSURE -> pressureUnits
        ConverterCategory.POWER -> powerUnits
        ConverterCategory.NUMBER_SYSTEM -> numberSystemUnits
    }

    fun defaultPairFor(category: ConverterCategory): Pair<String, String> = when (category) {
        ConverterCategory.CURRENCY -> "USD" to "INR"
        ConverterCategory.LENGTH -> "km" to "mi"
        ConverterCategory.AREA -> "sqft" to "sqm"
        ConverterCategory.VOLUME -> "l" to "gal_us"
        ConverterCategory.WEIGHT -> "kg" to "lb"
        ConverterCategory.TEMPERATURE -> "c" to "f"
        ConverterCategory.SPEED -> "kmh" to "kt"
        ConverterCategory.PRESSURE -> "hpa" to "psi"
        ConverterCategory.POWER -> "kw" to "hp"
        ConverterCategory.NUMBER_SYSTEM -> "dec" to "hex"
    }

    fun convert(
        category: ConverterCategory,
        fromUnitId: String,
        toUnitId: String,
        rawInput: String
    ): String {
        val units = unitsFor(category)
        val from = units.firstOrNull { it.id == fromUnitId } ?: units.firstOrNull() ?: return "0"
        val to = units.firstOrNull { it.id == toUnitId } ?: units.lastOrNull() ?: return "0"

        if (category == ConverterCategory.NUMBER_SYSTEM) {
            return convertBase(rawInput, from.radix, to.radix)
        }

        val inputVal = rawInput.toDoubleOrNull() ?: return "0"
        val resultVal = if (category == ConverterCategory.TEMPERATURE) {
            convertTemperature(inputVal, from.id, to.id)
        } else {
            val inBase = inputVal * from.toBaseFactor
            inBase / to.toBaseFactor
        }
        return formatNumericOutput(resultVal)
    }

    fun unitFormulaHint(
        category: ConverterCategory,
        fromUnitId: String,
        toUnitId: String
    ): String {
        if (category == ConverterCategory.NUMBER_SYSTEM) {
            val units = unitsFor(category)
            val from = units.firstOrNull { it.id == fromUnitId } ?: return ""
            val to = units.firstOrNull { it.id == toUnitId } ?: return ""
            return "Base ${from.radix} → Base ${to.radix}"
        }
        val units = unitsFor(category)
        val from = units.firstOrNull { it.id == fromUnitId } ?: return ""
        val to = units.firstOrNull { it.id == toUnitId } ?: return ""
        val convertedOne = convert(category, fromUnitId, toUnitId, "1")
        return "1 ${from.symbol} = $convertedOne ${to.symbol}"
    }

    private fun convertTemperature(value: Double, fromId: String, toId: String): Double {
        val celsius = when (fromId) {
            "c" -> value
            "f" -> (value - 32.0) * 5.0 / 9.0
            "k" -> value - 273.15
            else -> value
        }
        return when (toId) {
            "c" -> celsius
            "f" -> celsius * 9.0 / 5.0 + 32.0
            "k" -> celsius + 273.15
            else -> celsius
        }
    }

    private fun convertBase(rawInput: String, fromRadix: Int, toRadix: Int): String {
        val cleaned = rawInput.trim().uppercase(Locale.ROOT)
        if (cleaned.isBlank() || cleaned == "-") return "0"
        return try {
            val parsed = BigInteger(cleaned, fromRadix)
            parsed.toString(toRadix).uppercase(Locale.ROOT)
        } catch (_: NumberFormatException) {
            "Invalid"
        }
    }

    fun isValidInputCharForBase(key: String, radix: Int): Boolean {
        if (key.length != 1) return false
        val ch = key[0].uppercaseChar()
        return when (radix) {
            2 -> ch == '0' || ch == '1'
            8 -> ch in '0'..'7'
            10 -> ch in '0'..'9'
            16 -> ch in '0'..'9' || ch in 'A'..'F'
            else -> ch in '0'..'9'
        }
    }

    private fun formatNumericOutput(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        val abs = kotlin.math.abs(value)
        if (abs < 1e-12) return "0"
        val formatted = when {
            abs >= 100_000.0 -> String.format(Locale.US, "%,.2f", value)
            abs >= 1.0 -> String.format(Locale.US, "%,.4f", value)
            else -> String.format(Locale.US, "%.6f", value)
        }
        return if (formatted.contains('.')) {
            formatted.trimEnd('0').trimEnd('.')
        } else {
            formatted
        }
    }
}
