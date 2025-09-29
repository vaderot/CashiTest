package com.vaderot.cashi_test.utils

import com.vaderot.cashi_test.resources.ErrorStrings
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("PaymentValidator Tests")
class PaymentValidatorTest {

    private lateinit var errorStrings: ErrorStrings
    private lateinit var paymentValidator: PaymentValidator

    @BeforeEach
    fun setUp() {
        errorStrings = mockk()
        paymentValidator = PaymentValidator(errorStrings)
    }

    @Nested
    @DisplayName("Email Validation")
    inner class EmailValidation {

        @Test
        @DisplayName("Should return success for valid email")
        fun `should return success for valid email`() {
            // Given
            val validEmail = "test@example.com"

            // When
            val result = paymentValidator.validateEmail(validEmail)

            // Then
            assertThat(result.isSuccess).isTrue()
            assertThat(result.errorMessage).isNull()
        }

        @ParameterizedTest
        @ValueSource(strings = [
            "invalid-email",
            "@example.com",
            "test@",
            "test.example.com",
            "",
            "test@@example.com",
            "test@example@com"
        ])
        @DisplayName("Should return failure for invalid emails")
        fun `should return failure for invalid emails`(invalidEmail: String) {
            // Given
            val expectedErrorMessage = "Invalid email format"
            every { errorStrings.invalidEmail } returns expectedErrorMessage

            // When
            val result = paymentValidator.validateEmail(invalidEmail)

            // Then
            assertThat(result.isSuccess).isFalse()
            assertThat(result.errorMessage).isEqualTo(expectedErrorMessage)
        }
    }

    @Nested
    @DisplayName("Amount Validation")
    inner class AmountValidation {

        @Test
        @DisplayName("Should return success for positive amount")
        fun `should return success for positive amount`() {
            // Given
            val validAmount = 100.0

            // When
            val result = paymentValidator.validateAmount(validAmount)

            // Then
            assertThat(result.isSuccess).isTrue()
            assertThat(result.errorMessage).isNull()
        }

        @Test
        @DisplayName("Should return success for small positive amount")
        fun `should return success for small positive amount`() {
            // Given
            val validAmount = 0.01

            // When
            val result = paymentValidator.validateAmount(validAmount)

            // Then
            assertThat(result.isSuccess).isTrue()
            assertThat(result.errorMessage).isNull()
        }

        @ParameterizedTest
        @ValueSource(doubles = [0.0, -1.0, -100.0, -0.01])
        @DisplayName("Should return failure for non-positive amounts")
        fun `should return failure for non-positive amounts`(invalidAmount: Double) {
            // Given
            val expectedErrorMessage = "Amount must be greater than zero"
            every { errorStrings.invalidAmount } returns expectedErrorMessage

            // When
            val result = paymentValidator.validateAmount(invalidAmount)

            // Then
            assertThat(result.isSuccess).isFalse()
            assertThat(result.errorMessage).isEqualTo(expectedErrorMessage)
        }
    }

    @Nested
    @DisplayName("Currency Validation")
    inner class CurrencyValidation {

        @Test
        @DisplayName("Should return success for valid currency")
        fun `should return success for valid currency`() {
            // Given
            val validCurrency = "USD"

            // When
            val result = paymentValidator.validateCurrency(validCurrency)

            // Then
            assertThat(result.isSuccess).isTrue()
            assertThat(result.errorMessage).isNull()
        }

        @Test
        @DisplayName("Should return success for currency with spaces")
        fun `should return success for currency with spaces`() {
            // Given
            val validCurrency = " EUR "

            // When
            val result = paymentValidator.validateCurrency(validCurrency)

            // Then
            assertThat(result.isSuccess).isTrue()
            assertThat(result.errorMessage).isNull()
        }

        @ParameterizedTest
        @ValueSource(strings = ["", "   ", "\t", "\n"])
        @DisplayName("Should return failure for blank currencies")
        fun `should return failure for blank currencies`(invalidCurrency: String) {
            // Given
            val expectedErrorMessage = "Currency cannot be empty"
            every { errorStrings.invalidCurrency } returns expectedErrorMessage

            // When
            val result = paymentValidator.validateCurrency(invalidCurrency)

            // Then
            assertThat(result.isSuccess).isFalse()
            assertThat(result.errorMessage).isEqualTo(expectedErrorMessage)
        }
    }

    @Nested
    @DisplayName("ValidationResult Tests")
    inner class ValidationResultTests {

        @Test
        @DisplayName("Should create successful validation result")
        fun `should create successful validation result`() {
            // When
            val result = ValidationResult(true)

            // Then
            assertThat(result.isSuccess).isTrue()
            assertThat(result.errorMessage).isNull()
        }

        @Test
        @DisplayName("Should create failed validation result with error message")
        fun `should create failed validation result with error message`() {
            // Given
            val errorMessage = "Test error message"

            // When
            val result = ValidationResult(false, errorMessage)

            // Then
            assertThat(result.isSuccess).isFalse()
            assertThat(result.errorMessage).isEqualTo(errorMessage)
        }

        @Test
        @DisplayName("Should create failed validation result without error message")
        fun `should create failed validation result without error message`() {
            // When
            val result = ValidationResult(false)

            // Then
            assertThat(result.isSuccess).isFalse()
            assertThat(result.errorMessage).isNull()
        }
    }
} 