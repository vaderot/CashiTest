package com.vaderot.cashi_test.data.repository

import com.vaderot.cashi_test.data.mapper.toDto
import com.vaderot.cashi_test.domain.model.Payment
import com.vaderot.cashi_test.data.network.ApiServiceFactory
import com.vaderot.cashi_test.data.network.PaymentApiService
import com.vaderot.cashi_test.data.network.utils.NetworkError
import com.vaderot.cashi_test.data.network.utils.Result
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.serialization.SerializationException

class ApiPaymentRepositoryImpl(
    private val paymentApiService: PaymentApiService = ApiServiceFactory.createApiService()
)
    :BaseApRepository(){

    suspend fun precessPayment(payment: Payment): Result<Boolean, NetworkError> {
        val response = try {
            paymentApiService.precessPayment(payment.toDto())
        } catch(e: UnresolvedAddressException) {
            return Result.Error(NetworkError.NO_INTERNET)
        } catch(e: SerializationException) {
            return Result.Error(NetworkError.SERIALIZATION)
        } catch(e: Exception){
            return Result.Error(NetworkError.UNKNOWN)
        }

        return processApiResponse(response)
    }
} 