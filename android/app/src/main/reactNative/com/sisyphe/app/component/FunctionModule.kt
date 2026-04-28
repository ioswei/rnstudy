package com.sisyphe.app.component

import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import com.facebook.react.bridge.Callback
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.poseidon.Poseidon
import com.shield.Shield
import com.sisyphe.app.view.AddAddressActivityForRN
import com.sisyphe.config.SisypheConfig
import com.sisyphe.framework.Cache
import com.sisyphe.framework.IPreferenceInterface
import com.sisyphe.framework.event.CommonSwitchEvent
import com.sisyphe.framework.event.SwitchType
import com.sisyphe.gaea.pojo.response.CheckUpdateResponseX
import com.sisyphe.login.event.RnLoginOutEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.getAskQuestion
import com.sisyphe.toolkit.getCommunity
import com.sisyphe.toolkit.getLogoutProtocol
import com.sisyphe.toolkit.getPersonSdk
import com.sisyphe.toolkit.getThirdSdk
import com.sisyphe.toolkit.getUserPrivacy
import com.sisyphe.toolkit.getUserProtocol
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.versionName
import kotlinx.serialization.encodeToString
import org.greenrobot.eventbus.EventBus
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * React Native 调用 native 路由
 */
class FunctionModule(private val reactContext: ReactApplicationContext, private val preferenceInterface: IPreferenceInterface? = null) : ReactContextBaseJavaModule(reactContext) {

    override fun getName(): String {
        return "FunctionModule"
    }

    @Suppress("unused")
    @ReactMethod
    fun getVersion(callback: Callback) {
        callback.invoke(currentActivity?.versionName(splitSymbol = "."))
    }

    @Suppress("unused")
    @ReactMethod
    fun getH5Protocol(protocolType: String, callback: Callback) {
        when (protocolType) {
            ProtocolType.UserProtocol.name -> {
                callback.invoke(getUserProtocol())
            }

            ProtocolType.UserPrivacy.name -> {
                callback.invoke(getUserPrivacy())
            }

            ProtocolType.ThirdSdk.name -> {
                callback.invoke(getThirdSdk())
            }

            ProtocolType.PersonSdk.name -> {
                callback.invoke(getPersonSdk())
            }

            ProtocolType.LogoutProtocol.name -> {
                callback.invoke(getLogoutProtocol())
            }

            ProtocolType.Community.name -> {
                callback.invoke(getCommunity())
            }

            ProtocolType.AskQuestion.name -> {
                callback.invoke(getAskQuestion())
            }
        }
    }

    @Suppress("unused")
    @ReactMethod
    fun call(phoneNumber: String) {
        currentActivity?.startActivity(Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
        })
    }

    @Suppress("unused")
    @ReactMethod
    fun addAddressSave(name: String, phoneNum: String, area: String, detailArea: String, isChoose: Boolean) {
        currentActivity?.let {
            if (it is AddAddressActivityForRN) {
                it.addAddressSave(name, phoneNum, area, detailArea, isChoose)
            }
        }
    }

    @Suppress("unused")
    @ReactMethod
    fun openAreaPhoneDialog(areaCode: String, callback: Callback) {
        currentActivity?.let {
            if (it is AddAddressActivityForRN) {
                it.openAreaPhoneDialog(areaCode) { code ->
                    callback.invoke(code)
                }
            }
        }
    }

    @Suppress("unused")
    @ReactMethod
    fun openAreaDialog(callback: Callback) {
        currentActivity?.let {
            if (it is AddAddressActivityForRN) {
                it.openAreaDialog() { code ->
                    callback.invoke(code)
                }
            }
        }
    }

    /**
     * RN 调用 Native 获取加密参数
     */
    @Suppress("unused")
    @ReactMethod
    fun salt(params: String, environment: String, bodyType: String, callback: Callback) {
        val systemTimestamp = System.currentTimeMillis() + Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
        val signSalt = Shield.salt(
            timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(systemTimestamp),
            params = params,
            environment = if ("RELEASE" == environment) Shield.Environment.RELEASE else Shield.Environment.DEBUG,
            bodyType = if ("REQUEST_BODY" == bodyType) Shield.BodyType.REQUEST_BODY else Shield.BodyType.URL_QUERY,
            uppercase = true
        )

        callback.invoke(jsonInit().encodeToString(signSalt))
    }

    @Suppress("unused")
    @ReactMethod
    fun openUpdateDialog(params: String) {
        if (params.isNotEmpty()) {
            val response = jsonInit().decodeFromString<CheckUpdateResponseX>(params)
            preferenceInterface?.extractVersionUpdateForFunction(reactContext.currentActivity as AppCompatActivity, response) { isNew ->
                if (isNew) {
                    reactContext.toast("当前已是最新版本！")
                }
            }
        }
    }

    @Suppress("unused")
    @ReactMethod
    fun getUserToken(callback: Callback) {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
        callback.invoke(token)
    }

    @Suppress("unused")
    @ReactMethod
    fun getUserInfo(callback: Callback) {
        Cache.userInfo?.let {
            callback.invoke(jsonInit().encodeToString(it))
        } ?: callback.invoke("")
    }

    @Suppress("unused")
    @ReactMethod
    fun logout(callback: Callback) {
        EventBus.getDefault().post(RnLoginOutEvent())
        callback.invoke()
    }


    @Suppress("unused")
    @ReactMethod
    fun jumpMyCardbag() {
        EventBus.getDefault().post(CommonSwitchEvent(SwitchType.DIALOG_REQUEST_ACT_CARD_PACKAGE))
    }

    @Suppress("unused")
    @ReactMethod
    fun setStorage(key: String, value: String) {
        Poseidon.putString(key, value)
    }

    @Suppress("unused")
    @ReactMethod
    fun getStorage(key: String, callback: Callback) {
        callback.invoke(Poseidon.getString(key))
    }

    @Suppress("unused")
    @ReactMethod(isBlockingSynchronousMethod = true)
    fun getAPIHost(): String {
        return SisypheConfig.API_URL
    }

    @Suppress("unused")
    @ReactMethod(isBlockingSynchronousMethod = true)
    fun getWebAPIHost(): String {
        return SisypheConfig.H5_URL
    }

}

enum class ProtocolType {
    /**
     * 用户协议
     */
    UserProtocol,

    /**
     * 隐私政策
     */
    UserPrivacy,

    /**
     * 第三方共享清单
     */
    ThirdSdk,

    /**
     * 收集个人信息清单
     */
    PersonSdk,

    /**
     * 注销须知
     */
    LogoutProtocol,

    /**
     * 社区公约
     */
    Community,

    /**
     * 常见问题
     */
    AskQuestion,
}
