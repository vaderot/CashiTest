package com.vaderot.cashi_test.domain.model

data class SavePaymentFormState(
    val email: String = "",
    val amount: String = "",
    val currency: String = "",
    val emailError: String? = null,
    val amountError: String? = null,
    val currencyError: String? = null,
    val isValid: Boolean = false
)