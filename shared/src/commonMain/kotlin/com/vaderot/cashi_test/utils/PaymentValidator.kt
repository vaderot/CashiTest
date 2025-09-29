package com.vaderot.cashi_test.utils

import com.vaderot.cashi_test.resources.ErrorStrings

data class ValidationResult(
    val isSuccess: Boolean,
    val errorMessage: String? = null
)


class PaymentValidator(
    private val errorStrings: ErrorStrings
) {

    fun validateEmail(email: String): ValidationResult {
        val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        return if (emailRegex.matches(email)) {
            ValidationResult(true)
        } else {
            ValidationResult(false, errorStrings.invalidEmail)
        }
    }

    fun validateAmount(amount: Double): ValidationResult {
        return if (amount > 0.0) {
            ValidationResult(true)
        } else {
            ValidationResult(false, errorStrings.invalidAmount)
        }
    }

    fun validateCurrency(currency: String): ValidationResult {
        return if (currency.isNotBlank()) {
            ValidationResult(true)
        } else {
            ValidationResult(false, errorStrings.invalidCurrency)
        }
    }
}
