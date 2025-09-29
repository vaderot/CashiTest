package com.vaderot.cashi_test.data.mapper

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

fun Payment.toDto(): PaymentDto =
    PaymentDto(
        id = this.id,
        amount = this.amount,
        currency = this.currency,
        recipientEmail = this.recipientEmail,
        timestamp = this.timestamp
    )
