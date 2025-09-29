package com.vaderot.cashi_test.resources

import android.content.Context
import com.vaderot.cashi_test.R


class AndroidErrorStrings(private val context: Context) : ErrorStrings {
    override val invalidEmail: String
        get() = context.getString(R.string.error_invalid_email)

    override val invalidAmount: String
        get() = context.getString(R.string.error_invalid_amount)

    override val invalidCurrency: String
        get() = context.getString(R.string.error_invalid_currency)
}