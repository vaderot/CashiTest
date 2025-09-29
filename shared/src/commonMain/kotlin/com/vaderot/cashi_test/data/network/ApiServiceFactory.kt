package com.vaderot.cashi_test.data.network

import io.ktor.client.HttpClient

object ApiServiceFactory {
    fun createApiService(
        httpClient: HttpClient? = null
    ): PaymentApiService {
        val client = httpClient ?: ApiClient.getInstance().getClient()
        return PaymentApiServiceImpl(client)
    }
} 