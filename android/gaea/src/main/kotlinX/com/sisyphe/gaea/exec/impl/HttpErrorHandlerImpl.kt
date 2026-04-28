package com.sisyphe.gaea.exec.impl

import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.exec.IHttpErrorHandler
import com.sisyphe.gaea.exec.entity.ErrorType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject

@Deprecated("")
class HttpErrorHandlerImpl @Inject constructor() : IHttpErrorHandler {

    override suspend fun <T : SuperResponse> handle(response: Response<T>): RemoteWrapResponse<T> {
        return withContext(Dispatchers.Default) {
            when (val httpCode = response.code()) {
                ErrorType.NOT_FOUNT.code -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = ErrorType.NOT_FOUNT.code, errorMessage = ErrorType.NOT_FOUNT.errorMessage))
                }

                ErrorType.PARAMS_MISS.code -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = ErrorType.PARAMS_MISS.code, errorMessage = ErrorType.PARAMS_MISS.errorMessage))
                }

                ErrorType.AUTHORIZATION_INVALID.code -> {
                    RemoteWrapResponse.Error(
                        errorResponse = ErrorResponse(
                            errorType = ErrorType.AUTHORIZATION_INVALID.code,
                            errorMessage = ErrorType.AUTHORIZATION_INVALID.errorMessage
                        )
                    )
                }

                ErrorType.FLOW_CONTROL.code -> {
                    RemoteWrapResponse.Error(
                        errorResponse = ErrorResponse(
                            errorType = ErrorType.FLOW_CONTROL.code,
                            errorMessage = ErrorType.FLOW_CONTROL.errorMessage
                        )
                    )
                }

                else -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = httpCode, errorMessage = ErrorType.OTHER.errorMessage))
                }
            }
        }
    }

}