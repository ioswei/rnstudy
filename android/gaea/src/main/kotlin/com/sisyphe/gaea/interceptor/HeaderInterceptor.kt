package com.sisyphe.gaea.interceptor

import android.os.Build
import android.text.TextUtils
import com.poseidon.Poseidon
import com.shield.Shield
import com.sisyphe.config.Env
import com.sisyphe.config.SisypheConfig
import com.sisyphe.doraemon.ProtocolUtil
import com.sisyphe.toolkit.CommonConstant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.*

/**
 * 授权令牌：
 * token，用户登录后服务端返回的用户访问授权码
 *
 * APP版本号：
 * appVersion，用于版本管理控制
 *
 * 设备ID：
 * deviceUuid，设备唯一标识，用于广告追踪，数据统计
 *
 * 设备推送标识：
 * deviceToken，非必须，用于推送功能
 *
 * 设备名称：
 * deviceName，设备名称(如iPhone 5s等)，用于数据统计和问题排查
 *
 * 设备系统：
 * deviceOs，设备系统(如iOS 13等)，用于数据统计和问题排查
 *
 * 访问时间戳：
 * accessDate，访问时间有效期由服务端控制，用于控制有效访问
 */
class HeaderInterceptor : Interceptor, CoroutineScope by MainScope() {
    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
        builder.addHeader("Accept-Language", Locale.getDefault().language)

        //设置 token(解决登录是token不同步而报401问题)
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
        val hasExistAuthorization = if (token == "") {
            Poseidon.getString("token", "")
        } else {
            Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        }

        val versionName = Poseidon.getString(CommonConstant.EXTRA_VERSION_NAME)
        if (!TextUtils.isEmpty(hasExistAuthorization)) {
            builder.addHeader("Authorization", hasExistAuthorization)
        }

        val protocol = ProtocolUtil.protocol
        if (protocol.isNotEmpty()) {
            /* 网关隧道协议头 */
            builder.addHeader("x-xxf-instance-prefer", protocol)
        }

        //获取系统语言
        builder.addHeader("language", "zh_CN")
        //获取app版本号
        builder.addHeader("xxf_traffic_appversion", "android_${versionName.replace("_", ".")}")
        builder.addHeader("X-API-VERSION", versionName)
        builder.addHeader("X-App-Version", versionName.replace("_", "."))
        //获取系统型号
        builder.addHeader("deviceOs", Build.VERSION.RELEASE)
        //获取手机型号
        builder.addHeader("deviceName", Build.BRAND + " " + Build.MODEL)
        builder.addHeader("User-Agent", versionName + "  " + Build.BRAND + " " + Build.MODEL)
        builder.addHeader("deviceUuid", Poseidon.getString(CommonConstant.ANDROID_ID))
        builder.addHeader("devicePlatform", "Android")
        builder.addHeader("X-API-PLATFORM", "Android")
        builder.addHeader("x-xxf-access-origin", "APP")
        builder.addHeader("X-BASE-VERSION", "1")
        val mDeviceToken = Poseidon.getString(CommonConstant.SpKey.DEVICE_TOKEN)
        if (!TextUtils.isEmpty(mDeviceToken)) {
            builder.addHeader("clientId", mDeviceToken)
        }
        val accessDate = System.currentTimeMillis().toString()
        builder.addHeader("appVersion", versionName)
        builder.addHeader("accessDate", accessDate)
        builder.addHeader("UA", "app_sisyphe")
        val request = builder.build()
        val method = request.method
        val url = request.url
        builder.addHeader("method", method)
        builder.addHeader("url", url.encodedPath)

        val environment = when (SisypheConfig.ENV) {
            Env.DEV, Env.TEST -> Shield.Environment.DEBUG
            else -> Shield.Environment.RELEASE
        }

        val bodyType: Shield.BodyType
        val params: String

        when (method) {
            "POST" -> {
                val requestBuffer = Buffer()
                request.body?.writeTo(requestBuffer)
                params = requestBuffer.clone().readString(StandardCharsets.UTF_8)
                bodyType = if (request.body is FormBody) {
                    Shield.BodyType.URL_QUERY
                } else {
                    Shield.BodyType.REQUEST_BODY
                }
            }

            "GET" -> {
                val linkedHashMap = linkedMapOf<String, String?>()

                request.url.queryParameterNames.forEach { key ->
                    val valueList = request.url.queryParameterValues(key)
                    if (valueList.isNotEmpty()) {
                        val value = valueList[0]
                        linkedHashMap[key] = value
                    } else {
                        linkedHashMap[key] = ""
                    }
                }
                val sortedMap = linkedHashMap.toSortedMap()
                val sortedParams = sortedMap.entries.joinToString("&") { "${it.key}=${it.value}" }

                params = sortedParams
                bodyType = Shield.BodyType.URL_QUERY
            }

            else -> {
                params = request.url.query ?: ""
                bodyType = Shield.BodyType.URL_QUERY
            }
        }
        val current = Calendar.getInstance(Locale.CHINA).time.time / 1000L
        val system = current - Poseidon.getLong("SYSTEM_TIME_DURING_LOCAL_TIME", 0L)
        val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
        df.timeZone = TimeZone.getTimeZone("GMT+08")
        val timeString = df.format(Date(system * 1000))
        val salt = Shield.salt(
            timestamp = timeString,
            params = params,
            environment = environment,
            bodyType = bodyType,
            uppercase = true
        )

        builder.addHeader("appId", salt.appId)
        builder.addHeader("timestamp", salt.timestamp)
        builder.addHeader("nonce", salt.nonce)
        builder.addHeader("sign", salt.salt)

        val request2 = builder.build()
        return chain.proceed(request2)
    }
}