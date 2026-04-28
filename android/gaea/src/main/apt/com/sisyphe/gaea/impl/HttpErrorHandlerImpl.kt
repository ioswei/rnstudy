package com.sisyphe.gaea.impl

import android.app.Application
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.poseidon.Poseidon
import com.sisyphe.gaea.IHttpErrorHandler
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.provider.AlertDialogProvider
import com.sisyphe.toolkit.provider.AlertEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

class HttpErrorHandlerImpl(private val application: Application) : IHttpErrorHandler {

    @Autowired(name = Glue.alertDialogGlue)
    lateinit var alertDialogProvider: AlertDialogProvider

    companion object {
        private var alertShowCount = 0
    }

    init {
        ARouter.getInstance().inject(this)
    }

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
                    if (0 >= alertShowCount) {
                        alertShowCount++
                        alertDialogProvider.alert(
                            alertEntity = AlertEntity(
                                title = "提示",
                                message = "登录状态失效",
                            ),
                        ) {
                            Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, "")

                            alertShowCount = 0
                            ARouter.getInstance()
                                .build(Router.ActivityScope.MAIN_ACTIVITY)
                                .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, false)
                                .navigation()
                        }
                    }

                    RemoteWrapResponse.Error(
                        errorResponse = ErrorResponse(
                            errorType = ErrorType.AUTHORIZATION_INVALID.code,
                            errorMessage = ErrorType.AUTHORIZATION_INVALID.errorMessage
                        )
                    )
                }

                ErrorType.SOCKET_TIMEOUT.code -> {
                    RemoteWrapResponse.Error(
                        errorResponse = ErrorResponse(
                            errorType = ErrorType.SOCKET_TIMEOUT.code,
                            errorMessage = ErrorType.SOCKET_TIMEOUT.errorMessage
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