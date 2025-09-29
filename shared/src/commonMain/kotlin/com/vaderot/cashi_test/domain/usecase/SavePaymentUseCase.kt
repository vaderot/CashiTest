package com.vaderot.cashi_test.domain.usecase

import com.vaderot.cashi_test.domain.repository.FirestorePaymentRepository
import com.vaderot.cashi_test.domain.model.Payment
import com.vaderot.cashi_test.domain.model.SendPaymentUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class SavePaymentUseCase(
    private val repository: FirestorePaymentRepository
) {
    operator fun invoke(payment: Payment): Flow<SendPaymentUiState> = flow {
        emit(SendPaymentUiState.Loading)
        
        emitAll(repository.savePayment(payment).map { result ->
            result.fold(
                onSuccess = { SendPaymentUiState.Success },
                onFailure = { SendPaymentUiState.Error(it.message ?: "Unknown error") }
            )
        })
    }
}