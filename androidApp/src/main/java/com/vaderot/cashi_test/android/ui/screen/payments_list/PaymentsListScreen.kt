package com.vaderot.cashi_test.android.ui.screen.payments_list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import com.vaderot.cashi_test.android.ui.viewmodel.PaymentsListViewModel
import com.vaderot.cashi_test.domain.usecase.PaymentsListState
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsListScreen(
    onAddPaymentClick: () -> Unit,
    viewModel: PaymentsListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val isRefreshing = state is PaymentsListState.Loading
    val lazyListState = rememberLazyListState()


    val fabVisible by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemScrollOffset == 0 ||
                    lazyListState.isScrollInProgress.not()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment History") }
            )
        },
        floatingActionButton = {
            AnimatedVisibility(visible = fabVisible,
                enter = fadeIn(),
                exit = fadeOut()) {
                FloatingActionButton(
                    onClick = onAddPaymentClick,
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Send Payment"
                    )
                }
            }
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                viewModel.viewModelScope.launch {
                    viewModel.refresh()
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                when (state) {
                    is PaymentsListState.Error -> {
                        val message = (state as PaymentsListState.Error).message
                        Text("Error: $message")
                    }

                    is PaymentsListState.Success -> {
                        val payments = (state as PaymentsListState.Success).payments
                        LazyColumn(modifier = Modifier.fillMaxSize(),
                            state = lazyListState) {
                            items(payments) { payment ->
                                PaymentItem(payment = payment)
                            }
                        }
                    }

                    is PaymentsListState.Loading -> {
                        if (state !is PaymentsListState.Success) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}
