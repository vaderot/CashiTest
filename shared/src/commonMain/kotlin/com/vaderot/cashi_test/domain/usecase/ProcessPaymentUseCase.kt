package com.vaderot.cashi_test.domain.usecase


import com.vaderot.cashi_test.data.repository.ApiPaymentRepositoryImpl
import com.vaderot.cashi_test.domain.model.Payment
import com.vaderot.cashi_test.domain.model.SendPaymentUiState
import com.vaderot.cashi_test.data.network.utils.NetworkError
import com.vaderot.cashi_test.data.network.utils.Result

class ProcessPaymentUseCase(
    private val apiPaymentRepository: ApiPaymentRepositoryImpl
) {
    suspend operator fun invoke(payment: Payment): SendPaymentUiState {
        return when (val result = apiPaymentRepository.precessPayment(payment)) {
            is Result.Success -> {
                if (result.data) {
                    SendPaymentUiState.Loading // continue process
                } else {
                    SendPaymentUiState.Error("Payment processing failed")
                }
            }
            is Result.Error -> {
                SendPaymentUiState.Error(
                    when (result.error) {
                        NetworkError.NO_INTERNET -> "No internet connection"
                        NetworkError.SERIALIZATION -> "Data processing error"
                        else -> "Unknown error"
                    }
                )
            }
        }
    }
}