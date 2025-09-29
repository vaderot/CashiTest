package com.vaderot.cashi_test.data.network

import com.vaderot.cashi_test.data.model.PaymentDto
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.HttpResponse
import org.koin.core.definition.Callbacks

interface PaymentApiService {
    suspend fun precessPayment(payment: PaymentDto): HttpResponse
}

class PaymentApiServiceImpl(
    private val httpClient: HttpClient,
) : PaymentApiService {
    
    override suspend fun precessPayment(payment: PaymentDto): HttpResponse {
        return httpClient.post("/payments"){
            setBody(payment)
        }
    }
} 