package com.autoguide.app.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

object CurrencyFormatter {

    const val USD = "USD"
    const val UAH = "UAH"
    const val EUR = "EUR"

    private const val RATE_UAH = 41.5
    private const val RATE_EUR = 0.92

    val supportedCodes = listOf(USD, UAH, EUR)

    fun getCurrencyLabel(code: String): String = when (code) {
        UAH -> "UAH (₴)"
        EUR -> "EUR (€)"
        else -> "USD ($)"
    }

    fun convertFromUsd(priceUsd: Int, currencyCode: String): Int {
        if (priceUsd <= 0) return 0
        return when (currencyCode) {
            UAH -> (priceUsd * RATE_UAH).roundToInt()
            EUR -> (priceUsd * RATE_EUR).roundToInt()
            else -> priceUsd
        }
    }

    fun formatPrice(priceUsd: Int, currencyCode: String): String {
        val converted = convertFromUsd(priceUsd, currencyCode)
        val formatted = NumberFormat.getNumberInstance(Locale.US)
            .format(converted)
            .replace(',', ' ')

        return when (currencyCode) {
            UAH -> "$formatted ₴"
            EUR -> "€$formatted"
            else -> "$$formatted"
        }
    }
}