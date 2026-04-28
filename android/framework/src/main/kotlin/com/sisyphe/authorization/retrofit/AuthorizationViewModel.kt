package com.sisyphe.authorization.retrofit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.google.gson.Gson
import com.poseidon.Poseidon
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.response.UserInfoResponse
import com.sisyphe.authorization.retrofit.request.AuthorizationBaseRequest
import com.sisyphe.authorization.retrofit.request.CheckForgetPasswordMessageForOriginRequest
import com.sisyphe.authorization.retrofit.request.CheckMessageForOriginRequest
import com.sisyphe.authorization.retrofit.request.CheckPhoneFormatRequest
import com.sisyphe.authorization.retrofit.request.ForgetPasswordRequest
import com.sisyphe.authorization.retrofit.request.MessageLoginRequest
import com.sisyphe.authorization.retrofit.request.ModifyPasswordRequest
import com.sisyphe.authorization.retrofit.request.ModifyPhoneRequest
import com.sisyphe.authorization.retrofit.request.ModifyUserInfoRequest
import com.sisyphe.authorization.retrofit.request.PasswordLoginRequest
import com.sisyphe.authorization.retrofit.request.SendMessageForNewPhoneRequest
import com.sisyphe.authorization.retrofit.request.SendMessageRequest
import com.sisyphe.authorization.retrofit.request.WechatLoginRequest
import com.sisyphe.authorization.retrofit.response.AuthorizationUserInfoResponse
import com.sisyphe.authorization.retrofit.response.CheckMessageForOriginResponse
import com.sisyphe.authorization.retrofit.response.LoginResponse
import com.sisyphe.gaea.RetrofitClient
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.getMacAddress
import com.sisyphe.ui.ThirdPartEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus

open class AuthorizationViewModel(application: Application) : AndroidViewModel(application) {

    private val retrofit by lazy { RetrofitClient(application).retrofit }

    private val iAuthorizationApi by lazy { retrofit.create(IAuthorizationApi::class.java) }

    fun passwordLogin(request: PasswordLoginRequest): MutableLiveData<RemoteWrapResponse<LoginResponse>> {
        return MutableLiveData<RemoteWrapResponse<LoginResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.passwordLogin(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            Authorization.token = body.data
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(body)
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun messageLogin(request: MessageLoginRequest): MutableLiveData<RemoteWrapResponse<LoginResponse>> {
        return MutableLiveData<RemoteWrapResponse<LoginResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.messageLogin(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            Authorization.token = body.data
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(body)
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun wechatLogin(request: WechatLoginRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            val response = iAuthorizationApi.wechatLogin(request).execute()
            val code = response.code()
            if (response.isSuccessful && 200 == code) {
                val body = response.body()
                if (null != body) {
                    if ("000" == body.code) {
                        Authorization.token = body.data
                        EventBus.getDefault().post(ThirdPartEvent("200", ""))
                    } else {
//                        EventBus.getDefault().post(ThirdPartEvent(body.code, body.message))
                        EventBus.getDefault().post(ThirdPartEvent(CommonConstant.LoginErrorCode.UN_BAND_PHONE_ERROR, body.message))
                    }
                } else {
                    EventBus.getDefault().post(ThirdPartEvent(String.format("%d", ErrorType.IO_ERROR.code), ErrorType.IO_ERROR.errorMessage))
                }
            } else {
                EventBus.getDefault().post(ThirdPartEvent(String.format("%d", code), response.message()))
            }
        }
    }

    private var _sendMessageOfLiveData: MutableLiveData<RemoteWrapResponse<SuperResponse>> = MutableLiveData<RemoteWrapResponse<SuperResponse>>()

    val sendMessageOfLiveData: MutableLiveData<RemoteWrapResponse<SuperResponse>>
        get() = _sendMessageOfLiveData

    fun sendMessageForCompose(request: SendMessageRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            val response = iAuthorizationApi.sendMessage(request).execute()
            val code = response.code()
            if (response.isSuccessful && 200 == code) {
                val body = response.body()
                if (null != body) {
                    if ("000" == body.code) {
                        withContext(Dispatchers.Main) {
                            _sendMessageOfLiveData.value = RemoteWrapResponse.Success(response.body())
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            _sendMessageOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _sendMessageOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    _sendMessageOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                }
            }
        }
    }

    fun sendMessage(request: SendMessageRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.sendMessage(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun checkPhoneFormat(request: CheckPhoneFormatRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.checkPhoneFormat(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    private var _sendMessageForOriginPhoneOfLiveData: MutableLiveData<RemoteWrapResponse<SuperResponse>> = MutableLiveData<RemoteWrapResponse<SuperResponse>>()

    val sendMessageForOriginPhoneOfLiveData: MutableLiveData<RemoteWrapResponse<SuperResponse>>
        get() = _sendMessageForOriginPhoneOfLiveData

    fun sendMessageForOriginPhoneForCompose(request: AuthorizationBaseRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            val response = iAuthorizationApi.sendMessageForOriginPhone(request).execute()
            val code = response.code()
            if (response.isSuccessful && 200 == code) {
                val body = response.body()
                if (null != body) {
                    if ("000" == body.code) {
                        withContext(Dispatchers.Main) {
                            _sendMessageForOriginPhoneOfLiveData.value = RemoteWrapResponse.Success(response.body())
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            _sendMessageForOriginPhoneOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _sendMessageForOriginPhoneOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    _sendMessageForOriginPhoneOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                }
            }
        }
    }

    fun sendMessageForOriginPhone(request: AuthorizationBaseRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.sendMessageForOriginPhone(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun checkMessageForOrigin(request: CheckMessageForOriginRequest): MutableLiveData<RemoteWrapResponse<CheckMessageForOriginResponse>> {
        return MutableLiveData<RemoteWrapResponse<CheckMessageForOriginResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.checkMessageForOrigin(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }


    fun checkForgetPasswordMessageForOrigin(request: CheckForgetPasswordMessageForOriginRequest): MutableLiveData<RemoteWrapResponse<CheckMessageForOriginResponse>> {
        return MutableLiveData<RemoteWrapResponse<CheckMessageForOriginResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.checkForgetPasswordMessageForOrigin(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    private var _sendMessageForNewPhoneOfLiveData: MutableLiveData<RemoteWrapResponse<SuperResponse>> = MutableLiveData<RemoteWrapResponse<SuperResponse>>()

    val sendMessageForNewPhoneOfLiveData: MutableLiveData<RemoteWrapResponse<SuperResponse>>
        get() = _sendMessageForNewPhoneOfLiveData

    fun sendMessageForNewPhoneForCompose(request: SendMessageForNewPhoneRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            val response = iAuthorizationApi.sendMessageForNewPhone(request).execute()
            val code = response.code()
            if (response.isSuccessful && 200 == code) {
                val body = response.body()
                if (null != body) {
                    if ("000" == body.code) {
                        withContext(Dispatchers.Main) {
                            _sendMessageForNewPhoneOfLiveData.value = RemoteWrapResponse.Success(response.body())
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            _sendMessageForNewPhoneOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _sendMessageForNewPhoneOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    _sendMessageForNewPhoneOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                }
            }
        }
    }

    fun sendMessageForNewPhone(request: SendMessageForNewPhoneRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.sendMessageForNewPhone(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun modifyPhone(request: ModifyPhoneRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.modifyPhone(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun modifyPassword(request: ModifyPasswordRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.modifyPassword(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun forgetPassword(request: ForgetPasswordRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.forgetPassword(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun logout(request: AuthorizationBaseRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.logout(request).execute()
                Authorization.clearToken()
                Authorization.userInfo = UserInfoResponse()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun queryUserInfo(request: AuthorizationBaseRequest): MutableLiveData<RemoteWrapResponse<AuthorizationUserInfoResponse>> {
        return MutableLiveData<RemoteWrapResponse<AuthorizationUserInfoResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.queryUserInfo(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                                it.value?.response?.data?.let {
                                    Poseidon.putString(CommonConstant.APP_LOGIN_USER_INFO, Gson().toJson(it))
                                }
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun modifyUserInfo(request: ModifyUserInfoRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.modifyUserInfo(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    private val _modifyUserInfoOfLiveData: MutableLiveData<RemoteWrapResponse<SuperResponse>> = MutableLiveData()

    val modifyUserInfoOfLiveData: MutableLiveData<RemoteWrapResponse<SuperResponse>>
        get() = _modifyUserInfoOfLiveData

    fun modifyUserInfoForCompose(request: ModifyUserInfoRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            val response = iAuthorizationApi.modifyUserInfo(request).execute()
            val code = response.code()
            if (response.isSuccessful && 200 == code) {
                val body = response.body()
                if (null != body) {
                    if ("000" == body.code) {
                        withContext(Dispatchers.Main) {
                            _modifyUserInfoOfLiveData.value = RemoteWrapResponse.Success(response.body())
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            _modifyUserInfoOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _modifyUserInfoOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    _modifyUserInfoOfLiveData.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                }
            }
        }
    }

    fun modifyAccountInfo(request: ModifyUserInfoRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.modifyAccountInfo(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }

    fun modifyUserInfoBatch(request: ModifyUserInfoRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val response = iAuthorizationApi.modifyUserInfoBatch(request).execute()
                val code = response.code()
                if (response.isSuccessful && 200 == code) {
                    val body = response.body()
                    if (null != body) {
                        if ("000" == body.code) {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Success(response.body())
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = body.code.toInt(), errorMessage = body.message))
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = ErrorType.IO_ERROR.code, errorMessage = ErrorType.IO_ERROR.errorMessage))
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        it.value = RemoteWrapResponse.Error(ErrorResponse(errorType = code, errorMessage = response.message()))
                    }
                }
            }
        }
    }
}