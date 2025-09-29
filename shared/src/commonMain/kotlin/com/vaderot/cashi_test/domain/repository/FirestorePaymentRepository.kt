package com.vaderot.cashi_test.domain.repository

import com.vaderot.cashi_test.domain.model.Payment
import kotlinx.coroutines.flow.Flow

interface FirestorePaymentRepository {
    fun savePayment(payment: Payment): Flow<Result<Unit>>
    fun getPayments(): Flow<Result<List<Payment>>>
} 