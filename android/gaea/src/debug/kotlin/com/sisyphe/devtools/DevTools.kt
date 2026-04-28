package com.sisyphe.devtools

import android.app.Application
import android.content.Context
import android.content.Intent
import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.trojan
import java.net.InetSocketAddress
import java.net.Proxy

object DevTools {

    fun openDevBox(context: Context) {
        context.startActivity(Intent(context, DebugToolBoxActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        })
    }

    fun openSelfNavigation(context: Context) {
        context.startActivity(Intent(context, SelfNavigationActivity::class.java).apply {
        })
    }

    fun init(application: Application) {
    }

    fun startDevToolsService(context: Context) {
        context.startForegroundService(Intent(context, DevToolsService::class.java))
    }

    fun proxy(): Proxy {
        val proxyIp = Poseidon.getString(CommonConstant.SpKey.PROXY_IP, "")
        val proxyPort = Poseidon.getString(CommonConstant.SpKey.PROXY_PORT, "0")
        val proxyOpen = Poseidon.getBoolean(CommonConstant.SpKey.PROXY_OPEN, false)
        return if (proxyOpen && proxyIp.isNotEmpty() && proxyPort.isNotEmpty()) {
            try {
                Proxy(Proxy.Type.HTTP, InetSocketAddress(proxyIp, proxyPort.toInt()))
            } catch (e: NumberFormatException) {
                trojan.exception(e)
                Proxy.NO_PROXY
            }
        } else {
            Proxy.NO_PROXY
        }
    }
}