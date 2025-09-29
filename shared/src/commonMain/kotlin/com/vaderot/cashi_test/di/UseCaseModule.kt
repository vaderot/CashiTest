package com.vaderot.cashi_test.di

import com.vaderot.cashi_test.data.repository.ApiPaymentRepositoryImpl
import com.vaderot.cashi_test.domain.repository.FirestorePaymentRepository
import com.vaderot.cashi_test.domain.usecase.GetPaymentsUseCase
import com.vaderot.cashi_test.domain.usecase.ProcessPaymentUseCase
import com.vaderot.cashi_test.domain.usecase.SavePaymentUseCase
import org.koin.dsl.module

val useCaseModule = module {
    // Use cases
    factory { ProcessPaymentUseCase(get<ApiPaymentRepositoryImpl>()) }
    factory { SavePaymentUseCase(get<FirestorePaymentRepository>()) }
    factory { GetPaymentsUseCase(get<FirestorePaymentRepository>()) }
} 