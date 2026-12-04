package com.example.domain.auth

sealed interface MobileValidationResult {
    data class Valid(val normalizedTenDigits: String) : MobileValidationResult
    data object Empty : MobileValidationResult
    data object InvalidLength : MobileValidationResult
    data object InvalidIndianPrefix : MobileValidationResult
}

object IndianMobileValidator {
    private const val EXPECTED_LENGTH = 10
    private val VALID_STARTING_DIGITS = setOf('6', '7', '8', '9')

    fun sanitizeInput(raw: String): String =
        raw.filter { it.isDigit() }.take(EXPECTED_LENGTH)

    fun validate(rawInput: String): MobileValidationResult {
        val digits = rawInput.filter { it.isDigit() }
        return when {
            digits.isEmpty() -> MobileValidationResult.Empty
            digits.length != EXPECTED_LENGTH -> MobileValidationResult.InvalidLength
            digits.first() !in VALID_STARTING_DIGITS -> MobileValidationResult.InvalidIndianPrefix
            else -> MobileValidationResult.Valid(digits)
        }
    }

    fun formatDisplay(digits: String): String {
        val clean = sanitizeInput(digits)
        return if (clean.length > 5) {
            "${clean.substring(0, 5)} ${clean.substring(5)}"
        } else {
            clean
        }
    }
}
