package com.sisyphe.gaea.impl

import android.app.Application
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.IResponseHandler
import com.sisyphe.gaea.exec.entity.ErrorType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

class ResponseHandlerImpl(application: Application) : IResponseHandler {

    private val businessErrorHandler by lazy { BusinessErrorHandlerImpl() }

    private val httpErrorHandler by lazy { HttpErrorHandlerImpl(application) }

    private val converter by lazy { ConverterImpl() }

    override suspend fun <T : SuperResponse> handle(response: Response<T>): RemoteWrapResponse<T> {
        return withContext(Dispatchers.Default) {
            when (response.code()) {
                ErrorType.OK.code -> {
                    val result = response.body()
                    when (val code = converter.run(result)) {
                        ErrorType.OK.code -> {
                            RemoteWrapResponse.Success(response = result)
                        }

                        else -> {
                            businessErrorHandler.handle(code, result)
                        }
                    }
                }

                else -> {
                    httpErrorHandler.handle(response)
                }
            }
        }
    }

}