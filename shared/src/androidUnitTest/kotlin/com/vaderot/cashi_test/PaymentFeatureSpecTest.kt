package com.vaderot.cashi_test

import org.spekframework.spek2.Spek
import org.spekframework.spek2.style.specification.describe
import org.spekframework.spek2.style.specification.context
import org.spekframework.spek2.style.specification.it
import kotlin.test.assertEquals
import com.vaderot.cashi_test.domain.model.Payment
import com.vaderot.cashi_test.utils.PaymentValidator
import com.vaderot.cashi_test.utils.ValidationResult
import com.vaderot.cashi_test.resources.ErrorStrings

object PaymentFeatureSpecTest : Spek({

    // Мок для ErrorStrings, чтобы не зависеть от Android
    val testErrorStrings = object : ErrorStrings {
        override val invalidEmail: String = "Invalid email"
        override val invalidAmount: String = "Amount must be greater than 0"
        override val invalidCurrency: String = "Currency cannot be empty"
    }

    val validator = PaymentValidator(testErrorStrings)

    describe("Sending a payment") {

        context("when the user enters valid data") {
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 50.0,
                currency = "USD"
            )

            it("should return ValidationResult.Valid") {
                val result = validator.validateEmail(payment.recipientEmail)
                assertEquals(ValidationResult(true), result)
                
                val amountResult = validator.validateAmount(payment.amount)
                assertEquals(ValidationResult(true), amountResult)
                
                val currencyResult = validator.validateCurrency(payment.currency)
                assertEquals(ValidationResult(true), currencyResult)
            }
        }

        context("when the email is invalid") {
            val payment = Payment(
                recipientEmail = "invalid-email",
                amount = 50.0,
                currency = "USD"
            )

            it("should return an error about email") {
                val result = validator.validateEmail(payment.recipientEmail)
                assertEquals(ValidationResult(false, testErrorStrings.invalidEmail), result)
            }
        }

        context("when the email is empty") {
            val payment = Payment(
                recipientEmail = "",
                amount = 50.0,
                currency = "USD"
            )

            it("should return an error about email") {
                val result = validator.validateEmail(payment.recipientEmail)
                assertEquals(ValidationResult(false, testErrorStrings.invalidEmail), result)
            }
        }

        context("when the email contains only spaces") {
            val payment = Payment(
                recipientEmail = "   ",
                amount = 50.0,
                currency = "USD"
            )

            it("should return an error about email") {
                val result = validator.validateEmail(payment.recipientEmail)
                assertEquals(ValidationResult(false, testErrorStrings.invalidEmail), result)
            }
        }

        context("when the amount is zero") {
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 0.0,
                currency = "USD"
            )

            it("should return an error about amount") {
                val result = validator.validateAmount(payment.amount)
                assertEquals(ValidationResult(false, testErrorStrings.invalidAmount), result)
            }
        }

        context("when the amount is negative") {
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = -50.0,
                currency = "USD"
            )

            it("should return an error about amount") {
                val result = validator.validateAmount(payment.amount)
                assertEquals(ValidationResult(false, testErrorStrings.invalidAmount), result)
            }
        }

        context("when the amount is a small negative value") {
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = -0.01,
                currency = "USD"
            )

            it("should return an error about amount") {
                val result = validator.validateAmount(payment.amount)
                assertEquals(ValidationResult(false, testErrorStrings.invalidAmount), result)
            }
        }

        context("when the amount is a large negative value") {
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = -1000000.0,
                currency = "USD"
            )

            it("should return an error about amount") {
                val result = validator.validateAmount(payment.amount)
                assertEquals(ValidationResult(false, testErrorStrings.invalidAmount), result)
            }
        }

        context("when currency is missing") {
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 50.0,
                currency = ""
            )

            it("should return an error about currency") {
                val result = validator.validateCurrency(payment.currency)
                assertEquals(ValidationResult(false, testErrorStrings.invalidCurrency), result)
            }
        }

        context("when currency contains only spaces") {
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 50.0,
                currency = "   "
            )

            it("should return an error about currency") {
                val result = validator.validateCurrency(payment.currency)
                assertEquals(ValidationResult(false, testErrorStrings.invalidCurrency), result)
            }
        }

        context("when all fields are invalid") {
            val payment = Payment(
                recipientEmail = "",
                amount = -100.0,
                currency = ""
            )

            it("should return errors for all invalid fields") {
                val emailResult = validator.validateEmail(payment.recipientEmail)
                assertEquals(ValidationResult(false, testErrorStrings.invalidEmail), emailResult)
                
                val amountResult = validator.validateAmount(payment.amount)
                assertEquals(ValidationResult(false, testErrorStrings.invalidAmount), amountResult)
                
                val currencyResult = validator.validateCurrency(payment.currency)
                assertEquals(ValidationResult(false, testErrorStrings.invalidCurrency), currencyResult)
            }
        }
    }
}) 