package com.vaderot.cashi_test.android.data.mapper

import com.vaderot.cashi_test.android.data.model.FirestorePaymentDto
import com.vaderot.cashi_test.data.model.PaymentDto
import com.vaderot.cashi_test.domain.model.Payment

fun PaymentDto.toDomain(): Payment =
    Payment(
        id = this.id,
        amount = this.amount,
        currency = this.currency,
        recipientEmail = this.recipientEmail,
        timestamp = this.timestamp
    )

fun Payment.toFirestoreDto(): FirestorePaymentDto =
    FirestorePaymentDto(
        recipientEmail = this.recipientEmail,
        amount = this.amount,
        currency = this.currency
    )
