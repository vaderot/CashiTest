package com.vaderot.cashi_test.domain.usecase

import com.vaderot.cashi_test.data.repository.ApiPaymentRepositoryImpl
import com.vaderot.cashi_test.domain.model.Payment
import com.vaderot.cashi_test.domain.model.SendPaymentUiState
import com.vaderot.cashi_test.data.network.utils.NetworkError
import com.vaderot.cashi_test.data.network.utils.Result
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("ProcessPaymentUseCase Tests")
class ProcessPaymentUseCaseTest {

    private lateinit var mockApiPaymentRepositoryImpl: ApiPaymentRepositoryImpl
    private lateinit var processPaymentUseCase: ProcessPaymentUseCase

    @BeforeEach
    fun setUp() {
        mockApiPaymentRepositoryImpl = mockk()
        processPaymentUseCase = ProcessPaymentUseCase(mockApiPaymentRepositoryImpl)
    }

    @Nested
    @DisplayName("Success Scenarios")
    inner class SuccessScenarios {

        @Test
        @DisplayName("Should return Loading when payment processing succeeds with true")
        fun `should return Loading when payment processing succeeds with true`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockApiPaymentRepositoryImpl.precessPayment(payment) } returns Result.Success(true)

            // When
            val result = processPaymentUseCase(payment)

            // Then
            assertThat(result).isInstanceOf(SendPaymentUiState.Loading::class.java)
        }

        @Test
        @DisplayName("Should return Error when payment processing succeeds with false")
        fun `should return Error when payment processing succeeds with false`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockApiPaymentRepositoryImpl.precessPayment(payment) } returns Result.Success(false)

            // When
            val result = processPaymentUseCase(payment)

            // Then
            assertThat(result).isInstanceOf(SendPaymentUiState.Error::class.java)
            assertThat((result as SendPaymentUiState.Error).message).isEqualTo("Payment processing failed")
        }
    }

    @Nested
    @DisplayName("Error Scenarios")
    inner class ErrorScenarios {

        @Test
        @DisplayName("Should return Error with no internet message when NO_INTERNET error")
        fun `should return Error with no internet message when NO_INTERNET error`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockApiPaymentRepositoryImpl.precessPayment(payment) } returns Result.Error(
                NetworkError.NO_INTERNET)

            // When
            val result = processPaymentUseCase(payment)

            // Then
            assertThat(result).isInstanceOf(SendPaymentUiState.Error::class.java)
            assertThat((result as SendPaymentUiState.Error).message).isEqualTo("No internet connection")
        }

        @Test
        @DisplayName("Should return Error with serialization message when SERIALIZATION error")
        fun `should return Error with serialization message when SERIALIZATION error`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockApiPaymentRepositoryImpl.precessPayment(payment) } returns Result.Error(
                NetworkError.SERIALIZATION)

            // When
            val result = processPaymentUseCase(payment)

            // Then
            assertThat(result).isInstanceOf(SendPaymentUiState.Error::class.java)
            assertThat((result as SendPaymentUiState.Error).message).isEqualTo("Data processing error")
        }

        @Test
        @DisplayName("Should return Error with unknown message for other errors")
        fun `should return Error with unknown message for other errors`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockApiPaymentRepositoryImpl.precessPayment(payment) } returns Result.Error(
                NetworkError.UNKNOWN)

            // When
            val result = processPaymentUseCase(payment)

            // Then
            assertThat(result).isInstanceOf(SendPaymentUiState.Error::class.java)
            assertThat((result as SendPaymentUiState.Error).message).isEqualTo("Unknown error")
        }

        @Test
        @DisplayName("Should return Error with unknown message for REQUEST_TIMEOUT error")
        fun `should return Error with unknown message for REQUEST_TIMEOUT error`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockApiPaymentRepositoryImpl.precessPayment(payment) } returns Result.Error(
                NetworkError.REQUEST_TIMEOUT)

            // When
            val result = processPaymentUseCase(payment)

            // Then
            assertThat(result).isInstanceOf(SendPaymentUiState.Error::class.java)
            assertThat((result as SendPaymentUiState.Error).message).isEqualTo("Unknown error")
        }

        @Test
        @DisplayName("Should return Error with unknown message for UNAUTHORIZED error")
        fun `should return Error with unknown message for UNAUTHORIZED error`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockApiPaymentRepositoryImpl.precessPayment(payment) } returns Result.Error(
                NetworkError.UNAUTHORIZED)

            // When
            val result = processPaymentUseCase(payment)

            // Then
            assertThat(result).isInstanceOf(SendPaymentUiState.Error::class.java)
            assertThat((result as SendPaymentUiState.Error).message).isEqualTo("Unknown error")
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    inner class EdgeCases {

        @Test
        @DisplayName("Should handle payment with zero amount")
        fun `should handle payment with zero amount`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 0.0,
                currency = "USD"
            )
            coEvery { mockApiPaymentRepositoryImpl.precessPayment(payment) } returns Result.Success(true)

            // When
            val result = processPaymentUseCase(payment)

            // Then
            assertThat(result).isInstanceOf(SendPaymentUiState.Loading::class.java)
        }

        @Test
        @DisplayName("Should handle payment with empty email")
        fun `should handle payment with empty email`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockApiPaymentRepositoryImpl.precessPayment(payment) } returns Result.Success(true)

            // When
            val result = processPaymentUseCase(payment)

            // Then
            assertThat(result).isInstanceOf(SendPaymentUiState.Loading::class.java)
        }
    }
} 