package com.vaderot.cashi_test.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vaderot.cashi_test.android.ui.screen.SendPaymentScreen
import com.vaderot.cashi_test.android.ui.screen.payments_list.PaymentsListScreen

@Composable
fun CashiNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.PaymentsList.route) {
        composable(Screen.PaymentsList.route) {
            PaymentsListScreen(
                onAddPaymentClick = { navController.navigate(Screen.SendPayment.route) }
            )
        }

        composable(Screen.SendPayment.route) {
            SendPaymentScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
