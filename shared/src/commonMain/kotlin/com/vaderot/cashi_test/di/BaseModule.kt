package com.vaderot.cashi_test.di

import com.vaderot.cashi_test.data.repository.ApiPaymentRepositoryImpl
import com.vaderot.cashi_test.data.network.ApiClient
import com.vaderot.cashi_test.data.network.ApiServiceFactory
import com.vaderot.cashi_test.data.network.PaymentApiService
import org.koin.dsl.module

val baseModule = module {
    // Network dependencies
    single { ApiClient.getInstance().getClient() }
    single<PaymentApiService> { ApiServiceFactory.createApiService(get()) }
    single { ApiPaymentRepositoryImpl(get()) }
} 