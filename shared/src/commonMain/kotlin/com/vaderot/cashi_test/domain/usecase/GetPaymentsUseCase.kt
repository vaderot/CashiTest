package com.vaderot.cashi_test.domain.usecase

import com.vaderot.cashi_test.domain.repository.FirestorePaymentRepository
import com.vaderot.cashi_test.domain.model.Payment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

sealed class PaymentsListState {
    object Loading : PaymentsListState()
    data class Success(val payments: List<Payment>) : PaymentsListState()
    data class Error(val message: String) : PaymentsListState()
}

class GetPaymentsUseCase(
    private val repository: FirestorePaymentRepository
) {
    operator fun invoke(): Flow<PaymentsListState> = flow {
        emit(PaymentsListState.Loading)
        repository.getPayments().collect { result ->
            result.fold(
                onSuccess = { list ->
                    emit(PaymentsListState.Success(list.sortedByDescending { it.timestamp }))
                },
                onFailure = { e ->
                    emit(PaymentsListState.Error(e.message ?: "Unknown error"))
                }
            )
        }
    }
}