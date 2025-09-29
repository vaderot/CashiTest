package com.vaderot.cashi_test.domain.usecase

import com.vaderot.cashi_test.domain.repository.FirestorePaymentRepository
import com.vaderot.cashi_test.domain.model.Payment
import com.vaderot.cashi_test.domain.model.SendPaymentUiState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("SavePaymentUseCase Tests")
class SavePaymentUseCaseTest {

    private lateinit var mockFirestorePaymentRepository: FirestorePaymentRepository
    private lateinit var savePaymentUseCase: SavePaymentUseCase

    @BeforeEach
    fun setUp() {
        mockFirestorePaymentRepository = mockk()
        savePaymentUseCase = SavePaymentUseCase(mockFirestorePaymentRepository)
    }

    @Nested
    @DisplayName("Success Scenarios")
    inner class SuccessScenarios {

        @Test
        @DisplayName("Should return Loading then Success when payment saving succeeds")
        fun `should return Loading then Success when payment saving succeeds`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.success(Unit))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val states = mutableListOf<SendPaymentUiState>()
            result.collect { state ->
                states.add(state)
            }

            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(SendPaymentUiState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(SendPaymentUiState.Success::class.java)
        }

        @Test
        @DisplayName("Should emit Loading state first")
        fun `should emit Loading state first`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 50.0,
                currency = "EUR"
            )
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.success(Unit))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val firstState = result.first()
            assertThat(firstState).isInstanceOf(SendPaymentUiState.Loading::class.java)
        }
    }

    @Nested
    @DisplayName("Error Scenarios")
    inner class ErrorScenarios {

        @Test
        @DisplayName("Should return Loading then Error when repository throws exception")
        fun `should return Loading then Error when repository throws exception`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            val exception = RuntimeException("Database connection failed")
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.failure(exception))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val states = mutableListOf<SendPaymentUiState>()
            result.collect { state ->
                states.add(state)
            }

            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(SendPaymentUiState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(SendPaymentUiState.Error::class.java)
            assertThat((states[1] as SendPaymentUiState.Error).message).isEqualTo("Database connection failed")
        }

        @Test
        @DisplayName("Should return Error with unknown message when exception has no message")
        fun `should return Error with unknown message when exception has no message`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            val exception = RuntimeException()
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.failure(exception))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val states = mutableListOf<SendPaymentUiState>()
            result.collect { state ->
                states.add(state)
            }

            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(SendPaymentUiState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(SendPaymentUiState.Error::class.java)
            assertThat((states[1] as SendPaymentUiState.Error).message).isEqualTo("Unknown error")
        }

        @Test
        @DisplayName("Should return Error with custom error message")
        fun `should return Error with custom error message`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            val exception = IllegalStateException("Invalid payment data")
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.failure(exception))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val states = mutableListOf<SendPaymentUiState>()
            result.collect { state ->
                states.add(state)
            }

            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(SendPaymentUiState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(SendPaymentUiState.Error::class.java)
            assertThat((states[1] as SendPaymentUiState.Error).message).isEqualTo("Invalid payment data")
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
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.success(Unit))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val states = mutableListOf<SendPaymentUiState>()
            result.collect { state ->
                states.add(state)
            }

            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(SendPaymentUiState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(SendPaymentUiState.Success::class.java)
        }

        @Test
        @DisplayName("Should not handle payment with empty email")
        fun `should not handle payment with empty email`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.failure(Exception()))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val states = mutableListOf<SendPaymentUiState>()
            result.collect { state ->
                states.add(state)
            }

            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(SendPaymentUiState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(SendPaymentUiState.Error::class.java)
        }

        @Test
        @DisplayName("Should not handle payment with large amount")
        fun `should not handle payment with large amount`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 999999.99,
                currency = "USD"
            )
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.failure(Exception()))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val states = mutableListOf<SendPaymentUiState>()
            result.collect { state ->
                states.add(state)
            }

            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(SendPaymentUiState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(SendPaymentUiState.Error::class.java)
        }

        @Test
        @DisplayName("Should handle payment with different currencies")
        fun `should handle payment with different currencies`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "EUR"
            )
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.success(Unit))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val states = mutableListOf<SendPaymentUiState>()
            result.collect { state ->
                states.add(state)
            }

            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(SendPaymentUiState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(SendPaymentUiState.Success::class.java)
        }
    }

    @Nested
    @DisplayName("Flow Behavior")
    inner class FlowBehavior {

        @Test
        @DisplayName("Should emit states in correct order")
        fun `should emit states in correct order`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.success(Unit))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val states = mutableListOf<SendPaymentUiState>()
            result.collect { state ->
                states.add(state)
            }

            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(SendPaymentUiState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(SendPaymentUiState.Success::class.java)
        }

        @Test
        @DisplayName("Should complete flow after emitting final state")
        fun `should complete flow after emitting final state`() = runTest {
            // Given
            val payment = Payment(
                recipientEmail = "test@example.com",
                amount = 100.0,
                currency = "USD"
            )
            coEvery { mockFirestorePaymentRepository.savePayment(payment) } returns flowOf(Result.success(Unit))

            // When
            val result = savePaymentUseCase(payment)

            // Then
            val states = mutableListOf<SendPaymentUiState>()
            result.collect { state ->
                states.add(state)
            }

            // Flow should complete after collecting all states
            assertThat(states).hasSize(2)
        }
    }
} 