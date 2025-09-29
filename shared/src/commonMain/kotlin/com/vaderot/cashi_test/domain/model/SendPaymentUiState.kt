package com.vaderot.cashi_test.domain.model

sealed class SendPaymentUiState {
    object Idle : SendPaymentUiState()
    object Loading : SendPaymentUiState()
    object Success : SendPaymentUiState()
    data class Error(val message: String) : SendPaymentUiState()
}