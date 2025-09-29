package com.vaderot.cashi_test.android.ui.navigation

sealed class Screen(val route: String) {
    object PaymentsList : Screen("payments_list")
    object SendPayment : Screen("send_payment")
}