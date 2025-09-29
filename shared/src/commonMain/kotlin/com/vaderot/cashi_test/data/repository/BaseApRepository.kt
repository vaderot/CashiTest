package com.vaderot.cashi_test.data.repository

import com.vaderot.cashi_test.data.mapper.toDto
import com.vaderot.cashi_test.domain.model.Payment
import com.vaderot.cashi_test.data.network.utils.NetworkError
import com.vaderot.cashi_test.data.network.utils.Result
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.serialization.SerializationException

abstract class BaseApRepository
{
    suspend inline fun <reified T> processApiResponse(response: HttpResponse): Result<T, NetworkError> {

//        val response = try {
//            paymentApiService.precessPayment(payment.toDto())
//        } catch(e: UnresolvedAddressException) {
//            return Result.Error(NetworkError.NO_INTERNET)
//        } catch(e: SerializationException) {
//            return Result.Error(NetworkError.SERIALIZATION)
//        }

        return when(response.status.value) {
            in 200..299 -> {
                val precessSuccessResult = response.body<T>()
                Result.Success(precessSuccessResult)
            }
            401 -> Result.Error(NetworkError.UNAUTHORIZED)
            409 -> Result.Error(NetworkError.CONFLICT)
            408 -> Result.Error(NetworkError.REQUEST_TIMEOUT)
            413 -> Result.Error(NetworkError.PAYLOAD_TOO_LARGE)
            in 500..599 -> Result.Error(NetworkError.SERVER_ERROR)
            else -> Result.Error(NetworkError.UNKNOWN)
        }
    }
}