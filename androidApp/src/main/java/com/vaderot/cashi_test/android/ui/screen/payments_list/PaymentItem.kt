package com.vaderot.cashi_test.android.ui.screen.payments_list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vaderot.cashi_test.domain.model.Payment
import com.vaderot.cashi_test.utils.formatDate

@Composable
fun PaymentItem(payment: Payment, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        elevation = CardDefaults.cardElevation()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "To: ${payment.recipientEmail}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Amount: ${payment.amount} ${payment.currency}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Date: ${formatDate(payment.timestamp)}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PaymentItemPreview() {
    PaymentItem(
        payment = Payment(
            id = "1",
            recipientEmail = "alice@example.com",
            amount = 75.99,
            currency = "EUR",
            timestamp = System.currentTimeMillis()
        ),
        modifier = Modifier.padding(16.dp)
    )
}