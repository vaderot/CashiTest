package com.vaderot.cashi_test.android.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaderot.cashi_test.domain.model.Payment
import com.vaderot.cashi_test.domain.model.SavePaymentFormState
import com.vaderot.cashi_test.domain.model.SendPaymentUiState
import com.vaderot.cashi_test.domain.usecase.ProcessPaymentUseCase
import com.vaderot.cashi_test.domain.usecase.SavePaymentUseCase
import com.vaderot.cashi_test.utils.PaymentValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SendPaymentViewModel(
    private val processPaymentUseCase: ProcessPaymentUseCase,
    private val savePaymentUseCase: SavePaymentUseCase,
    private val validator: PaymentValidator
) : ViewModel() {

    private val _uiState = MutableStateFlow<SendPaymentUiState>(SendPaymentUiState.Idle)
    val uiState: StateFlow<SendPaymentUiState> = _uiState

    // Form state with errors
    private val _formState = MutableStateFlow(
        SavePaymentFormState()
    )
    val formState: StateFlow<SavePaymentFormState> = _formState


    // No need for initialize method anymore - dependencies are injected

    fun sendPayment(payment: Payment) {
        viewModelScope.launch {
            _uiState.value = SendPaymentUiState.Loading

            // 1. Validation (before any API requests)
            val emailValidation = validator.validateEmail(payment.recipientEmail)
            val amountValidation = validator.validateAmount(payment.amount)
            val currencyValidation = validator.validateCurrency(payment.currency)

            // Check validation errors
            if (!emailValidation.isSuccess || !amountValidation.isSuccess || !currencyValidation.isSuccess) {
                _formState.value = _formState.value.copy(
                    emailError = if (!emailValidation.isSuccess) emailValidation.errorMessage else null,
                    amountError = if (!amountValidation.isSuccess) amountValidation.errorMessage else null,
                    currencyError = if (!currencyValidation.isSuccess) currencyValidation.errorMessage else null
                )
                _uiState.value = SendPaymentUiState.Idle
                return@launch
            }

            // 2. Process payment via API
            val processState = processPaymentUseCase(payment)
            if (processState is SendPaymentUiState.Error) {
                _uiState.value = processState
                return@launch
            }

            // 3. Save payment to Firestore
            savePaymentUseCase(payment).collect { saveState ->
                _uiState.value = saveState
            }
        }
    }


//    fun sendTestPayment() {
//        val payment = Payment(
//            id = "",
//            amount = 42.0,
//            currency = "USD",
//            recipientEmail = "test@example.com",
//            timestamp = System.currentTimeMillis()
//        )
//
//        savePayment(payment)
//    }
//
//    fun savePayment(payment: Payment) {
//        viewModelScope.launch {
//            savePaymentUseCase(payment).collect { state ->
//                _sendPaymentUiState.value = state
//
//                // Update form state when validation errors occur
//                if (state is SendPaymentUiState.ValidationError) {
//                    _formState.value = _formState.value.copy(
//                        emailError = state.emailError,
//                        amountError = state.amountError,
//                        currencyError = state.currencyError
//                    )
//                }
//            }
//        }
//    }

    fun resetSavePaymentState() {
        _uiState.value = SendPaymentUiState.Idle
        _formState.value = SavePaymentFormState()
    }

    fun updateFormState(
        email: String = _formState.value.email,
        amount: String = _formState.value.amount,
        currency: String = _formState.value.currency
    ) {
        _formState.value = _formState.value.copy(
            email = email,
            amount = amount,
            currency = currency,
            emailError = null,
            amountError = null,
            currencyError = null
        )
    }
}