package com.vaderot.cashi_test.domain.usecase

import com.vaderot.cashi_test.domain.repository.FirestorePaymentRepository
import com.vaderot.cashi_test.domain.model.Payment
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("GetPaymentsUseCase Tests")
class GetPaymentsUseCaseTest {

    private lateinit var mockRepository: FirestorePaymentRepository
    private lateinit var getPaymentsUseCase: GetPaymentsUseCase

    @BeforeEach
    fun setUp() {
        mockRepository = mockk()
        getPaymentsUseCase = GetPaymentsUseCase(mockRepository)
    }

    @Nested
    @DisplayName("Success Scenarios")
    inner class SuccessScenarios {
        @Test
        @DisplayName("Should emit Loading then Success with sorted payments when repository returns payments")
        fun `should emit Loading then Success with sorted payments when repository returns payments`() = runTest {
            // Given
            val payments = listOf(
                Payment(id = "1", amount = 10.0, currency = "USD", recipientEmail = "a@a.com", timestamp = 100),
                Payment(id = "2", amount = 20.0, currency = "USD", recipientEmail = "b@b.com", timestamp = 200)
            )
            coEvery { mockRepository.getPayments() } returns flowOf(Result.success(payments))

            // When
            val states = mutableListOf<PaymentsListState>()
            getPaymentsUseCase().collect { states.add(it) }

            // Then
            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(PaymentsListState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(PaymentsListState.Success::class.java)
            val resultPayments = (states[1] as PaymentsListState.Success).payments
            assertThat(resultPayments).containsExactly(
                payments[1], payments[0] // sorted by timestamp descending
            )
        }

        @Test
        @DisplayName("Should emit Loading then Success with empty list when repository returns empty list")
        fun `should emit Loading then Success with empty list when repository returns empty list`() = runTest {
            // Given
            coEvery { mockRepository.getPayments() } returns flowOf(Result.success(emptyList()))

            // When
            val states = mutableListOf<PaymentsListState>()
            getPaymentsUseCase().collect { states.add(it) }

            // Then
            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(PaymentsListState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(PaymentsListState.Success::class.java)
            val resultPayments = (states[1] as PaymentsListState.Success).payments
            assertThat(resultPayments).isEmpty()
        }
    }

    @Nested
    @DisplayName("Error Scenarios")
    inner class ErrorScenarios {
        @Test
        @DisplayName("Should emit Loading then Error when repository returns failure with message")
        fun `should emit Loading then Error when repository returns failure with message`() = runTest {
            // Given
            coEvery { mockRepository.getPayments() } returns flowOf(Result.failure(Exception("Test error")))

            // When
            val states = mutableListOf<PaymentsListState>()
            getPaymentsUseCase().collect { states.add(it) }

            // Then
            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(PaymentsListState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(PaymentsListState.Error::class.java)
            val errorMsg = (states[1] as PaymentsListState.Error).message
            assertThat(errorMsg).isEqualTo("Test error")
        }

        @Test
        @DisplayName("Should emit Error with unknown message when exception has no message")
        fun `should emit Error with unknown message when exception has no message`() = runTest {
            // Given
            coEvery { mockRepository.getPayments() } returns flowOf(Result.failure(Exception()))

            // When
            val states = mutableListOf<PaymentsListState>()
            getPaymentsUseCase().collect { states.add(it) }

            // Then
            assertThat(states).hasSize(2)
            assertThat(states[0]).isInstanceOf(PaymentsListState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(PaymentsListState.Error::class.java)
            val errorMsg = (states[1] as PaymentsListState.Error).message
            assertThat(errorMsg).isEqualTo("Unknown error")
        }
    }

    @Nested
    @DisplayName("Flow Behavior")
    inner class FlowBehavior {
        @Test
        @DisplayName("Should emit states in correct order")
        fun `should emit states in correct order`() = runTest {
            // Given
            coEvery { mockRepository.getPayments() } returns flowOf(Result.success(emptyList()))

            // When
            val states = mutableListOf<PaymentsListState>()
            getPaymentsUseCase().collect { states.add(it) }

            // Then
            assertThat(states[0]).isInstanceOf(PaymentsListState.Loading::class.java)
            assertThat(states[1]).isInstanceOf(PaymentsListState.Success::class.java)
        }
    }
} 