package com.vaderot.cashi_test.android.di

import com.vaderot.cashi_test.android.data.repository.AndroidFirestorePaymentRepository
import com.vaderot.cashi_test.domain.repository.FirestorePaymentRepository
import com.vaderot.cashi_test.resources.AndroidErrorStrings
import com.vaderot.cashi_test.resources.ErrorStrings
import com.vaderot.cashi_test.utils.PaymentValidator
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidModule = module {
    // Android-specific dependencies
    single<ErrorStrings> { AndroidErrorStrings(androidContext()) }
    factory { PaymentValidator(get<ErrorStrings>()) }
    
    // Android repository implementation
    single<FirestorePaymentRepository> { AndroidFirestorePaymentRepository() }
} 