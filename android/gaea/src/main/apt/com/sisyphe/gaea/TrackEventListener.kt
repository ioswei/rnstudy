package com.sisyphe.gaea

import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.toolkit.IEventInject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.Call
import okhttp3.EventListener
import okhttp3.Protocol
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Proxy

class TrackEventListener : EventListener() {

//    @Mortise(name = "/gaea/trackLambdaEvent")
    @Autowired(name = "/framework/trackLambdaEvent")
    lateinit var eventInject: IEventInject

    init {
        ARouter.getInstance().inject(this)
    }

    override fun callFailed(call: Call, ioe: IOException) {
        super.callFailed(call, ioe)
        eventInject.trackLambda("callFailed") {
            val request = call.request()
            buildJsonObject {
                put("SystemErrorType", "general")
                put("SystemEventType", request.method)
                put("SystemData", buildJsonObject {
                    put("url", request.url.toString())
                    put("requestBody", request.body?.toString())
                    put("errorMessage", ioe.message)
                })
            }
        }
    }

    override fun connectFailed(call: Call, inetSocketAddress: InetSocketAddress, proxy: Proxy, protocol: Protocol?, ioe: IOException) {
        super.connectFailed(call, inetSocketAddress, proxy, protocol, ioe)
        eventInject.trackLambda("connectFailed") {
            val request = call.request()
            buildJsonObject {
                put("SystemErrorType", "general")
                put("SystemEventType", request.method)
                put("SystemData", buildJsonObject {
                    put("url", request.url.toString())
                    put("requestBody", request.body?.toString())
                    put("errorMessage", ioe.message)
                })
            }
        }
    }

    override fun requestFailed(call: Call, ioe: IOException) {
        super.requestFailed(call, ioe)
        eventInject.trackLambda("requestFailed") {
            val request = call.request()
            buildJsonObject {
                put("SystemErrorType", "general")
                put("SystemEventType", request.method)
                put("SystemData", buildJsonObject {
                    put("url", request.url.toString())
                    put("requestBody", request.body?.toString())
                    put("errorMessage", ioe.message)
                })
            }
        }
    }

    override fun responseFailed(call: Call, ioe: IOException) {
        super.responseFailed(call, ioe)
        eventInject.trackLambda("responseFailed") {
            val request = call.request()
            buildJsonObject {
                put("SystemErrorType", "general")
                put("SystemEventType", request.method)
                put("SystemData", buildJsonObject {
                    put("url", request.url.toString())
                    put("requestBody", request.body?.toString())
                    put("errorMessage", ioe.message)
                })
            }
        }
    }
}