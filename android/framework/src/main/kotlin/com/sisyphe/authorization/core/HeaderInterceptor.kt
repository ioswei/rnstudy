package com.sisyphe.authorization.core

import com.poseidon.Poseidon.getLong
import com.shield.Shield
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.Environment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class HeaderInterceptor : Interceptor, CoroutineScope by MainScope() {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
        val request = builder.build()
        val method = request.method
        builder.addHeader("method", method)

        val environment = when (Authorization.host) {
            Environment.PRE_PRD.host, Environment.PRD.host -> Shield.Environment.RELEASE
            else -> Shield.Environment.DEBUG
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
        val system = current - getLong("SYSTEM_TIME_DURING_LOCAL_TIME", 0L)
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