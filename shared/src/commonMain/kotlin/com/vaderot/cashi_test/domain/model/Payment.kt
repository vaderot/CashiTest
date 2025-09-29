package com.vaderot.cashi_test.domain.model

data class Payment(
    val id: String = "",
    val amount: Double,
    val currency: String,
    val recipientEmail: String,
    val timestamp: Long = 0L
) 