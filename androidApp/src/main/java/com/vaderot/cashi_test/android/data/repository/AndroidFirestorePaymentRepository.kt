package com.vaderot.cashi_test.android.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.vaderot.cashi_test.android.data.model.FirestorePaymentDto
import com.vaderot.cashi_test.data.mapper.toDomain
import com.vaderot.cashi_test.data.model.PaymentDto
import com.vaderot.cashi_test.domain.repository.FirestorePaymentRepository
import com.vaderot.cashi_test.domain.model.Payment
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import android.util.Log
import com.vaderot.cashi_test.android.data.mapper.toFirestoreDto

class AndroidFirestorePaymentRepository: FirestorePaymentRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("payments")

    companion object {
        private const val TAG = "AndroidFirestorePaymentRepository"
    }

    override fun savePayment(payment: Payment): Flow<Result<Unit>> = flow {
        try {
            //FirestoreDto is used to set payment timestamp on the server side
            collection.add(payment.toFirestoreDto()).await()
            emit(Result.success(Unit))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun getPayments(): Flow<Result<List<Payment>>> = callbackFlow {
        val listener = collection.orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                if (snapshot == null) {
                    trySend(Result.failure(Exception("Snapshot is null")))
                    return@addSnapshotListener
                }

                val list = snapshot.documents.mapNotNull { doc ->
                    try {
//                        val dto = doc.toObject(PaymentDto::class.java)
                        doc.data?.let { data->
                            val id = doc.id
                            val recipientEmail = data["recipientEmail"] as? String ?: ""
                            val amount = (data["amount"] as? Number)?.toDouble() ?: 0.0
                            val currency = data["currency"] as? String ?: ""
                            val timestampObj = doc.getTimestamp("timestamp")
                            val timestamp = timestampObj?.seconds?.times(1000) ?: 0L

                            val dto = PaymentDto(
                                id = id,
                                recipientEmail = recipientEmail,
                                amount = amount,
                                currency = currency,
                                timestamp = timestamp
                            )
                            dto.toDomain()
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Firestore error: ", e)
                        null
                    }
                }
                trySend(Result.success(list))
            }

        awaitClose { listener.remove() }
    }
}