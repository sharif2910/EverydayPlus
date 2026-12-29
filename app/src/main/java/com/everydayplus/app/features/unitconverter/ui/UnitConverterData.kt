package com.everydayplus.app.features.unitconverter.ui

enum class UnitCategory(val label: String) {
    LENGTH("Length"), WEIGHT("Weight"), TEMPERATURE("Temperature"), VOLUME("Volume")
}

data class UnitOption(val label: String, val toBaseMultiplier: Double)

val unitsByCategory: Map<UnitCategory, List<UnitOption>> = mapOf(
    UnitCategory.LENGTH to listOf(
        UnitOption("Meters", 1.0),
        UnitOption("Kilometers", 1000.0),
        UnitOption("Centimeters", 0.01),
        UnitOption("Miles", 1609.34),
        UnitOption("Feet", 0.3048),
        UnitOption("Inches", 0.0254)
    ),
    UnitCategory.WEIGHT to listOf(
        UnitOption("Kilograms", 1.0),
        UnitOption("Grams", 0.001),
        UnitOption("Pounds", 0.453592),
        UnitOption("Ounces", 0.0283495)
    ),
    UnitCategory.VOLUME to listOf(
        UnitOption("Liters", 1.0),
        UnitOption("Milliliters", 0.001),
        UnitOption("Gallons", 3.78541),
        UnitOption("Cups", 0.24)
    )
)

fun convertLinear(value: Double, from: UnitOption, to: UnitOption): Double {
    val base = value * from.toBaseMultiplier
    return base / to.toBaseMultiplier
}

fun convertTemperature(value: Double, from: String, to: String): Double {
    val celsius = when (from) {
        "Celsius" -> value
        "Fahrenheit" -> (value - 32) * 5 / 9
        "Kelvin" -> value - 273.15
        else -> value
    }
    return when (to) {
        "Celsius" -> celsius
        "Fahrenheit" -> celsius * 9 / 5 + 32
        "Kelvin" -> celsius + 273.15
        else -> celsius
    }
}
