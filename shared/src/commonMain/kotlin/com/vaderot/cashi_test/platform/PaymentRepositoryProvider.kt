package com.vaderot.cashi_test.platform

import com.vaderot.cashi_test.domain.repository.FirestorePaymentRepository

expect object PaymentRepositoryProvider {
    fun provide(): FirestorePaymentRepository

}