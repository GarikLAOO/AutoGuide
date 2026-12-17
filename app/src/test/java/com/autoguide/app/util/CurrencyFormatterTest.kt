package com.autoguide.app.util

import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyFormatterTest {

    @Test
    fun `convertFromUsd returns exact amount for USD`() {
        assertEquals(36500, CurrencyFormatter.convertFromUsd(36500, CurrencyFormatter.USD))
    }

    @Test
    fun `convertFromUsd correctly converts to UAH and EUR`() {
        assertEquals(41500, CurrencyFormatter.convertFromUsd(1000, CurrencyFormatter.UAH))
        assertEquals(920, CurrencyFormatter.convertFromUsd(1000, CurrencyFormatter.EUR))
    }

    @Test
    fun `convertFromUsd returns zero for non-positive prices`() {
        assertEquals(0, CurrencyFormatter.convertFromUsd(0, CurrencyFormatter.UAH))
        assertEquals(0, CurrencyFormatter.convertFromUsd(-500, CurrencyFormatter.EUR))
    }

    @Test
    fun `formatPrice formats USD UAH and EUR with spaces and currency symbols`() {
        assertEquals("$36 500", CurrencyFormatter.formatPrice(36500, CurrencyFormatter.USD))
        assertEquals("41 500 ₴", CurrencyFormatter.formatPrice(1000, CurrencyFormatter.UAH))
        assertEquals("€920", CurrencyFormatter.formatPrice(1000, CurrencyFormatter.EUR))
    }

    @Test
    fun `getCurrencyLabel returns readable labels and USD fallback`() {
        assertEquals("UAH (₴)", CurrencyFormatter.getCurrencyLabel(CurrencyFormatter.UAH))
        assertEquals("EUR (€)", CurrencyFormatter.getCurrencyLabel(CurrencyFormatter.EUR))
        assertEquals("USD ($)", CurrencyFormatter.getCurrencyLabel("UNKNOWN"))
    }
}