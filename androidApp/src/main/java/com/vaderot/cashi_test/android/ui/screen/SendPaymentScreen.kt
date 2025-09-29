package com.vaderot.cashi_test.android.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vaderot.cashi_test.android.ui.viewmodel.SendPaymentViewModel
import com.vaderot.cashi_test.domain.model.Payment
import com.vaderot.cashi_test.domain.model.SendPaymentUiState
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendPaymentScreen(
    onBackClick: () -> Unit,
    viewModel: SendPaymentViewModel = koinInject()
) {
    val result by viewModel.uiState.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Handle success and error messages in Snackbar
    LaunchedEffect(result) {
        when (val currentResult = result) {
            is SendPaymentUiState.Success -> {
                snackbarHostState.showSnackbar("✅ Payment sent successfully")
                viewModel.resetSavePaymentState()
            }

            is SendPaymentUiState.Error -> {
                snackbarHostState.showSnackbar("❌ Error: ${currentResult.message}")
                viewModel.resetSavePaymentState()
            }

            is SendPaymentUiState.Idle -> {
                // Clear validation errors when returning to idle
                viewModel.updateFormState()
            }

            else -> {}
        }
    }

    var email by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var selectedCurrency by rememberSaveable { mutableStateOf("USD") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    val currencies = listOf("USD", "EUR")

    Scaffold(topBar = {
        TopAppBar(title = { Text("Send Payment") }, navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
        })
    }, snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextField(
                value = email,
                onValueChange = {
                    email = it
                    viewModel.updateFormState(email = it)
                },
                label = { Text("Recipient Email") },
                isError = formState.emailError != null,
                supportingText = formState.emailError?.let { { Text(it) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = amount,
                onValueChange = {
                    val filteredAmount = it.filter { c -> c.isDigit() || c == '.' }
                    amount = filteredAmount
                    viewModel.updateFormState(amount = filteredAmount)
                },
                label = { Text("Amount") },
                isError = formState.amountError != null,
                supportingText = formState.amountError?.let { { Text(it) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Currency selection dropdown
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                OutlinedTextField(
                    value = selectedCurrency,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Currency") },
                    isError = formState.currencyError != null,
                    supportingText = formState.currencyError?.let { { Text(it) } },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                    currencies.forEach { currency ->
                        DropdownMenuItem(text = { Text(currency) }, onClick = {
                            selectedCurrency = currency
                            viewModel.updateFormState(currency = currency)
                            dropdownExpanded = false
                        })
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    // Hide keyboard when sending payment
                    keyboardController?.hide()

                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    val payment = Payment(
                        id = "",
                        recipientEmail = email,
                        amount = parsedAmount,
                        currency = selectedCurrency
                    )
                    viewModel.sendPayment(payment)
                },
                enabled = result !is SendPaymentUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                if (result is SendPaymentUiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Processing...")
                } else {
                    Text("Send Payment")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}