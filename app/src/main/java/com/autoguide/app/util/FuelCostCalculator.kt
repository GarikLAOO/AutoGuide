package com.autoguide.app.util

import kotlin.math.roundToInt

data class FuelCostResult(
    val monthlyUnits: Double,
    val monthlyCost: Double,
    val yearlyCost: Double
)

object FuelCostCalculator {


    fun calculate(
        consumptionPer100Km: Double,
        monthlyDistanceKm: Int,
        pricePerUnit: Double
    ): FuelCostResult {
        if (consumptionPer100Km <= 0.0 || monthlyDistanceKm <= 0 || pricePerUnit <= 0.0) {
            return FuelCostResult(0.0, 0.0, 0.0)
        }
        val monthlyUnits = (monthlyDistanceKm / 100.0) * consumptionPer100Km
        val monthlyCost = monthlyUnits * pricePerUnit
        val yearlyCost = monthlyCost * 12.0

        return FuelCostResult(
            monthlyUnits = (monthlyUnits * 10.0).roundToInt() / 10.0,
            monthlyCost = monthlyCost.roundToInt().toDouble(),
            yearlyCost = yearlyCost.roundToInt().toDouble()
        )
    }

    fun defaultPriceForFuel(fuelType: String): Double = when (fuelType) {
        "Електро" -> 12.0   // грн за 1 кВт·год
        "Дизель" -> 56.0    // грн за 1 л
        else -> 58.0        // грн за 1 л бензину (включно з гібридом)
    }

    fun unitLabelForFuel(fuelType: String): String =
        if (fuelType == "Електро") "кВт·год" else "л"
}