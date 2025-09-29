package com.vaderot.cashi_test.android.di

import com.vaderot.cashi_test.android.ui.viewmodel.PaymentsListViewModel
import com.vaderot.cashi_test.android.ui.viewmodel.SendPaymentViewModel
import com.vaderot.cashi_test.domain.usecase.GetPaymentsUseCase
import com.vaderot.cashi_test.domain.usecase.ProcessPaymentUseCase
import com.vaderot.cashi_test.domain.usecase.SavePaymentUseCase
import com.vaderot.cashi_test.utils.PaymentValidator
import org.koin.dsl.module

val viewModelModule = module {
    // ViewModels
    factory { SendPaymentViewModel(get<ProcessPaymentUseCase>(), get<SavePaymentUseCase>(), get<PaymentValidator>()) }
    factory { PaymentsListViewModel(get<GetPaymentsUseCase>()) }
} 