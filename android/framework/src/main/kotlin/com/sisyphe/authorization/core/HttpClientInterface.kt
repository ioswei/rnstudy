package com.sisyphe.authorization.core

import android.accounts.NetworkErrorException
import com.poseidon.Poseidon
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.Authorization.token
import com.sisyphe.authorization.request.BaseRequest
import com.sisyphe.authorization.request.GeettestParamsRequest
import com.sisyphe.authorization.request.OneKeyLoginRequest
import com.sisyphe.authorization.request.SmsBindRequest
import com.sisyphe.authorization.request.ThirdPartBindRequest
import com.sisyphe.authorization.request.UnBindThirdPartRequest
import com.sisyphe.authorization.response.GeettestParamsResponse
import com.sisyphe.authorization.response.OneKeyInfoResponse
import com.sisyphe.authorization.response.ThirdPartInfoResponse
import com.sisyphe.authorization.response.UserLoginInfoResponse
import com.sisyphe.config.DomainMapping
import com.sisyphe.config.IDomainMapping
import com.sisyphe.config.MultipleDomainInterceptor
import com.sisyphe.devtools.DevTools
import com.sisyphe.doraemon.ProtocolUtil
import com.sisyphe.toolkit.CommonConstant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/**
 * 网络请求核心类
 */
@Deprecated("")
internal object HttpClientInterface : CoroutineScope by MainScope(), IDomainMapping {

    private const val MediaType_Json = "application/json;charset=utf-8"

    private val HTTP_OK = 200

    private val client by lazy {
        OkHttpClient.Builder()
            .callTimeout(Authorization.timeout, TimeUnit.SECONDS)
            .connectTimeout(Authorization.timeout, TimeUnit.SECONDS)
            .readTimeout(Authorization.timeout, TimeUnit.SECONDS)
            .writeTimeout(Authorization.timeout, TimeUnit.SECONDS)
            .addNetworkInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .addNetworkInterceptor(HeaderInterceptor())
            .addInterceptor(MultipleDomainInterceptor(this))
            .proxy(DevTools.proxy())
            .build()
    }

    private fun coreRequest(url: String, contentBody: String, success: (String) -> Unit, failure: (String, String) -> Unit) {
        launch(Dispatchers.IO) {
            val requestBuilder = Request.Builder().url(url)
//            requestBuilder.addHeader("deviceUuid", Poseidon.getString("MMKV_EXTRA_MAC_ADDRESS"))
            requestBuilder.addHeader("deviceUuid", Poseidon.getString(CommonConstant.ANDROID_ID))
            requestBuilder.addHeader("X-API-PLATFORM", "Android")
            val protocol = ProtocolUtil.protocol
            if (protocol.isNotEmpty()) {
                requestBuilder.header("x-xxf-instance-prefer", protocol)
            }
            val mToken = token
            if (true == mToken?.isNotEmpty()) {
                requestBuilder.header("Authorization", mToken)
            }

            try {
                val response = client
                    .newCall(requestBuilder.post(contentBody.toRequestBody(MediaType_Json.toMediaType())).build())
                    .execute()
                val code = response.code
                val message = response.message
                val string = response.body?.string()
                withContext(Dispatchers.Main) {
                    when (code) {
                        HTTP_OK -> {
                            if (true == string?.isNotEmpty()) {
                                val baseResponse = string.baseConvert()
                                when (baseResponse.code) {
                                    "000" -> {
                                        success.invoke(string)
                                    }

                                    "200012" -> {
                                        failure.invoke("404", baseResponse.message)
                                    }

                                    "200008", "200009" -> {
                                        failure.invoke("401", baseResponse.message)
                                    }

                                    else -> {
                                        failure.invoke(baseResponse.code, baseResponse.message)
                                    }
                                }
                            } else {
                                failure.invoke("500", "服务器未返回数据")
                            }
                        }

                        else -> {
                            failure.invoke(code.toString(), message)
                        }
                    }
                }
            } catch (e: NetworkErrorException) {
                withContext(Dispatchers.Main) {
                    failure.invoke("500", "请检查网络")
                }
            } catch (e: SocketTimeoutException) {
                withContext(Dispatchers.Main) {
                    failure.invoke("500", "请检查网络")
                }
            } catch (e: UnknownHostException) {
                withContext(Dispatchers.Main) {
                    failure.invoke("500", "请检查网络")
                }
            } catch (e: ConnectException) {
                withContext(Dispatchers.Main) {
                    failure.invoke("500", "请检查网络")
                }
            } catch (e: InterruptedIOException) {
                withContext(Dispatchers.Main) {
                    failure.invoke("500", "请检查网络")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    failure.invoke("500", "请检查网络")
                }
            }
        }
    }

    internal fun login(oneKeyLoginRequest: OneKeyLoginRequest, success: () -> Unit, failure: (String, String) -> Unit) {
        coreRequest(Api.ONE_KEY_LOGIN, oneKeyLoginRequest.convert(),
            success = {
                token = JSONObject(it).optString("data")
                success.invoke()
            },
            failure = { code, message ->
                failure.invoke(code, message)
            })
    }

    internal fun loginInfoCheck(baseRequest: BaseRequest, success: (UserLoginInfoResponse) -> Unit, failure: (String, String) -> Unit) {
        coreRequest(Api.LOGIN_LAST_INFO_CHECK, baseRequest.convert(),
            success = {
                success.invoke(it.userLoginInfoConvert())
            },
            failure = { code, message ->
                failure.invoke(code, message)
            })
    }

    internal fun unbind(unBindThirdPartRequest: UnBindThirdPartRequest, success: () -> Unit, failure: (String, String) -> Unit) {
        coreRequest(Api.UNBIND_THIRD_PART, unBindThirdPartRequest.convert(),
            success = {
                success.invoke()
            },
            failure = { code, message ->
                failure.invoke(code, message)
            })
    }

    internal fun bind(thirdPartBindRequest: ThirdPartBindRequest, success: () -> Unit, failure: (String, String) -> Unit) {
        coreRequest(Api.THIRD_PART_BIND, thirdPartBindRequest.convert(),
            success = {
                success.invoke()
            },
            failure = { code, message ->
                failure.invoke(code, message)
            })
    }

    internal fun smsBind(smsBindRequest: SmsBindRequest, success: () -> Unit, failure: (String, String) -> Unit) {
        coreRequest(Api.SMS_BIND, smsBindRequest.convert(),
            success = {
                token = JSONObject(it).optString("data")
                success.invoke()
            },
            failure = { code, message ->
                failure.invoke(code, message)
            })
    }

    internal fun getThirdPartCode(baseRequest: BaseRequest, success: (ThirdPartInfoResponse) -> Unit, failure: (String, String) -> Unit) {
        coreRequest(Api.GET_THIRD_PART_CODE, baseRequest.convert(),
            success = {
                success.invoke(it.thirdPartInfoConvert())
            },
            failure = { code, message ->
                failure.invoke(code, message)
            })
    }

    internal fun getOneKeyCode(baseRequest: BaseRequest, success: (OneKeyInfoResponse) -> Unit, failure: (String, String) -> Unit) {
        coreRequest(Api.GET_ONE_KEY_CODE, baseRequest.convert(),
            success = {
                success.invoke(it.oneKeyInfoConvert())
            },
            failure = { code, message ->
                failure.invoke(code, message)
            })
    }

    internal fun geettestParams(geettestParamsRequest: GeettestParamsRequest, success: (GeettestParamsResponse) -> Unit, failure: (String, String) -> Unit) {
        coreRequest(Api.GEETTEST_SENSEBOOT_PARAMS, geettestParamsRequest.convert(),
            success = {
                success.invoke(it.geettestParamsInfoConvert())
            },
            failure = { code, message ->
                failure.invoke(code, message)
            })
    }

    override fun filterDomainMapper(domainMapping: DomainMapping): DomainMapping {
        return domainMapping
    }

}