package com.sisyphe.gaea.exec.impl

import android.accounts.NetworkErrorException
import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.exec.IHttpExceptionHandler
import com.sisyphe.gaea.exec.entity.ErrorType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

@Deprecated("")
class HttpExceptionHandlerImpl @Inject constructor() : IHttpExceptionHandler {

    override suspend fun <T : SuperResponse> handle(exception: Exception): RemoteWrapResponse<T> {
        return withContext(Dispatchers.Main) {
            when (exception) {
                is IOException -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                }

                is UnknownHostException -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = ErrorType.UNKNOWN_HOST.code, errorMessage = ErrorType.UNKNOWN_HOST.errorMessage))
                }

                is NetworkErrorException -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = ErrorType.NETWORK_ERROR.code, errorMessage = ErrorType.NETWORK_ERROR.errorMessage))
                }

                is ConnectException -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = ErrorType.NETWORK_UNREACHABLE.code, errorMessage = ErrorType.NETWORK_UNREACHABLE.errorMessage))
                }

                is SocketTimeoutException -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = ErrorType.SOCKET_TIMEOUT.code, errorMessage = ErrorType.SOCKET_TIMEOUT.errorMessage))
                }

                else -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = ErrorType.OTHER.code, errorMessage = ErrorType.OTHER.errorMessage))
                }
            }
        }
    }

}