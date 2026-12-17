package com.autoguide.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FuelCostCalculatorTest {

    @Test
    fun `calculate returns expected monthly and yearly costs for petrol car`() {
        val result = FuelCostCalculator.calculate(
            consumptionPer100Km = 6.5,
            monthlyDistanceKm = 1000,
            pricePerUnit = 56.0
        )

        assertEquals(65.0, result.monthlyUnits, 0.01)
        assertEquals(3640.0, result.monthlyCost, 0.01)
        assertEquals(43680.0, result.yearlyCost, 0.01)
    }

    @Test
    fun `calculate returns zeros when monthly distance is zero`() {
        val result = FuelCostCalculator.calculate(
            consumptionPer100Km = 5.2,
            monthlyDistanceKm = 0,
            pricePerUnit = 55.0
        )

        assertEquals(0.0, result.monthlyUnits, 0.01)
        assertEquals(0.0, result.monthlyCost, 0.01)
        assertEquals(0.0, result.yearlyCost, 0.01)
    }

    @Test
    fun `unitLabelForFuel distinguishes electric vehicles from fuel cars`() {
        val electricUnit = FuelCostCalculator.unitLabelForFuel("Електро")
        val petrolUnit = FuelCostCalculator.unitLabelForFuel("Бензин")

        assertTrue(electricUnit.contains("кВт"))
        assertNotEquals(petrolUnit, electricUnit)
    }

    @Test
    fun `defaultPriceForFuel returns positive prices and cheaper electricity`() {
        val petrolPrice = FuelCostCalculator.defaultPriceForFuel("Бензин")
        val electricPrice = FuelCostCalculator.defaultPriceForFuel("Електро")

        assertTrue(petrolPrice > 0.0)
        assertTrue(electricPrice > 0.0)
        assertTrue(electricPrice < petrolPrice)
    }
}