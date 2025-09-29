package com.vaderot.cashi_test.data.model

import kotlinx.serialization.Serializable


@Serializable
data class PaymentDto(
    var id: String = "",
    var recipientEmail: String = "",
    var amount: Double = 0.0,
    var currency: String = "",
    var timestamp: Long = 0L
) 