package com.sisyphe.gaea.impl

import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.IBusinessErrorHandler
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BusinessErrorHandlerImpl : IBusinessErrorHandler {

    private val converter by lazy { ConverterImpl() }

    override suspend fun <T : SuperResponse> handle(code: Int, result: T?): RemoteWrapResponse<T> {
        return withContext(Dispatchers.Default) {
            when (converter.run(result)) {
                ErrorType.LOGIN_EXPIRE.code -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(tracker = "", code, ErrorType.LOGIN_EXPIRE.errorMessage))
                }

                ErrorType.NO_PERMISSION.code -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(tracker = "", code, result?.message ?: ErrorType.OTHER.errorMessage))
                }

                ErrorType.UPDATE_INTERCEPTOR.code -> {
                    val errorMessage = result?.message
                    if (true == errorMessage?.isNotEmpty()) {
                        ARouter.getInstance().build(Router.ActivityScope.updateInterceptorDialogActivity)
                            .withString(CommonConstant.BundleKey.CATEGORY_ID, errorMessage)
                            .navigation()
                    }
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = ErrorType.UPDATE_INTERCEPTOR.code, errorMessage = errorMessage ?: ErrorType.UPDATE_INTERCEPTOR.errorMessage))
                }

                else -> {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(tracker = "", code, result?.message ?: ErrorType.OTHER.errorMessage))
                }
            }
        }
    }

}