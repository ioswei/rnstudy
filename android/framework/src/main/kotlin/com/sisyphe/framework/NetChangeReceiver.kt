package com.sisyphe.framework

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import com.sisyphe.framework.utils.NetUtil


class NetChangeReceiver : BroadcastReceiver() {
    var listener: NetChangeListener? = null

    override fun onReceive(context: Context, intent: Intent) {
        // 如果相等的话就说明网络状态发生了变化
        if (intent.action == ConnectivityManager.CONNECTIVITY_ACTION) {
            val netWorkState = NetUtil.getNetWorkState(context)
            // 当网络发生变化，判断当前网络状态，并通过NetEvent回调当前网络状态
            if (listener != null) {
                listener?.onChangeListener(netWorkState)
            }
        }
    }

    // 自定义接口
    interface NetChangeListener {
        fun onChangeListener(status: Int)
    }

    fun setNetChangeListener(changeListener: NetChangeListener?) {
        listener = changeListener
    }
}