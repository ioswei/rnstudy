package com.sisyphe.gaea.exec.impl

import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.exec.IBusinessErrorHandler
import com.sisyphe.gaea.exec.IConverter
import com.sisyphe.gaea.exec.IHttpErrorHandler
import com.sisyphe.gaea.exec.IResponseHandler
import com.sisyphe.gaea.exec.entity.ErrorType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject

@Deprecated("")
class ResponseHandlerImpl @Inject constructor() : IResponseHandler {

    @Inject
    lateinit var businessErrorHandler: IBusinessErrorHandler

    @Inject
    lateinit var httpErrorHandler: IHttpErrorHandler

    @Inject
    lateinit var converter: IConverter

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