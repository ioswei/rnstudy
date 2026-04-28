package com.sisyphe.mobile.push

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import com.sisyphe.toolkit.CommonConstant

class NotificationHelper(context: Context?) : ContextWrapper(context) {

    private var manager: NotificationManager? = null
        get() {
            if (field == null) {
                field = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            }
            return field
        }

    init {
        val chan1 = NotificationChannel(CommonConstant.NOTIFICATION_CHANNEL, CommonConstant.NOTIFICATION_CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT)
        chan1.lightColor = Color.GREEN
        chan1.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        manager!!.createNotificationChannel(chan1)
    }

    companion object {

        /**
         * 注册通知栏渠道
         */
        fun registerNotificationChannel(context: Context) {
            val channel = NotificationChannel(
                CommonConstant.NOTIFICATION_CHANNEL,
                CommonConstant.NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "西西弗"
                enableVibration(false)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

    }
}