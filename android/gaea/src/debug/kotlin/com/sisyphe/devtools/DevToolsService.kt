package com.sisyphe.devtools

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.sisyphe.gaea.R

/**
 * 开发工具箱前台服务（只为更快触达）
 */
class DevToolsService : Service() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createNotification()
        startForeground(1, notification)
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(NotificationChannel("devtools", "开发工具箱", NotificationManager.IMPORTANCE_HIGH))
    }

    /**
     * 创建通知栏
     */
    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, "devtools")
            .setContentTitle("开发工具箱")
            .setContentText("点击或长按")
            .setSmallIcon(R.drawable.ic_dev_tools)
            .setLargeIcon(Icon.createWithResource(this, R.drawable.ic_dev_tools))
            .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, DebugToolBoxActivity::class.java), PendingIntent.FLAG_IMMUTABLE))
            .setOngoing(true)
            .addAction(
                R.drawable.ic_dev_tools,
                "切换环境",
                PendingIntent.getActivity(
                    this,
                    1,
                    Intent().apply { setClassName(this@DevToolsService, "com.sisyphe.config.SwitchEnvironmentActivity") },
                    PendingIntent.FLAG_IMMUTABLE
                )
            )
            .addAction(
                R.drawable.ic_dev_tools,
                "配置代理",
                PendingIntent.getActivity(
                    this,
                    2,
                    Intent().apply { setClassName(this@DevToolsService, "com.sisyphe.config.ProxyConfigActivity") },
                    PendingIntent.FLAG_IMMUTABLE
                )
            )
            .addAction(
                R.drawable.ic_dev_tools,
                "构建信息",
                PendingIntent.getActivity(
                    this,
                    3,
                    Intent().apply { setClassName(this@DevToolsService, "com.sisyphe.config.BuildInfoActivity") },
                    PendingIntent.FLAG_IMMUTABLE
                )
            )
            .build()
    }
}