package com.vaderot.cashi_test.android.data.model

import com.google.firebase.firestore.FieldValue

data class FirestorePaymentDto(
    val recipientEmail: String,
    val amount: Double,
    val currency: String,
    val timestamp: Any = FieldValue.serverTimestamp()
)