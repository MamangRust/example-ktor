package com.sanedge.utilities

// RandomUtils.kt
import kotlin.random.Random

/**
 * Generates a random 16-digit Visa-like credit card number with a valid Luhn check digit.
 *
 * @return A Visa-like credit card number as a string (e.g., "4123456789012347")
 */
fun randomVcc(): String {
    // Generate 15 random digits
    val randomPart = (1..15).map { Random.nextInt(0, 10) }.joinToString("")

    // Prepend "4" for Visa
    val partialCardNumber = "4$randomPart"

    // Calculate Luhn check digit
    val checkDigit = calculateCheckDigit(partialCardNumber)

    // Return full 16-digit number
    return "$partialCardNumber$checkDigit"
}

/**
 * Calculates the Luhn check digit for a given number string.
 *
 * @param number The partial card number (without check digit)
 * @return The Luhn check digit (0–9)
 */
fun calculateCheckDigit(number: String): Int {
    var sum = 0
    var alternate = false

    // Process from right to left
    for (char in number.reversed()) {
        val digit = char.digitToInt()

        var processedDigit = digit
        if (alternate) {
            processedDigit *= 2
            if (processedDigit > 9) {
                processedDigit -= 9
            }
        }

        sum += processedDigit
        alternate = !alternate
    }

    return (10 - (sum % 10)) % 10
}