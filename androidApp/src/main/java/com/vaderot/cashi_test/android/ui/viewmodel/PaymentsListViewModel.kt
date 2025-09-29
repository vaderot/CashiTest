package com.vaderot.cashi_test.android.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaderot.cashi_test.domain.usecase.GetPaymentsUseCase
import com.vaderot.cashi_test.domain.usecase.PaymentsListState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest

class PaymentsListViewModel(
    private val getPaymentsUseCase: GetPaymentsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<PaymentsListState>(PaymentsListState.Loading)
    val state: StateFlow<PaymentsListState> = _state

    private val _refreshTrigger = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            _refreshTrigger.collectLatest {
                getPaymentsUseCase().collect { newState ->
                    _state.value = newState
                }
            }
        }
    }

    fun refresh() {
        _refreshTrigger.value += 1
    }
}