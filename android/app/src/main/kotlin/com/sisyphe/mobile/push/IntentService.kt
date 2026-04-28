package com.sisyphe.mobile.push

import android.content.Context
import com.igexin.sdk.GTIntentService
import com.igexin.sdk.message.GTCmdMessage
import com.igexin.sdk.message.GTNotificationMessage
import com.igexin.sdk.message.GTTransmitMessage
import com.poseidon.Poseidon
import com.sisyphe.mobile.event.NotifyMessageEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.jsonInit
import com.troy.Trojan

/**
 * 推送服务
 */
class IntentService : GTIntentService() {

    private lateinit var notificationHelper: NotificationHelper

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    override fun onCreate() {
        super.onCreate()
        notificationHelper = NotificationHelper(this)
    }

    override fun onReceiveServicePid(context: Context, i: Int) {
        trojan.debug("onReceiveServicePid")
    }

    /**
     * 绑定个推接收 cid
     *
     * @param context context
     * @param pushCid pushCid
     */
    override fun onReceiveClientId(context: Context, pushCid: String) {
        if (pushCid.isNotEmpty()) {
            Poseidon.putString(CommonConstant.SpKey.DEVICE_TOKEN, pushCid)
        }
    }

    /**
     * 处理透传消息
     *
     * @param context context
     * @param msg
     */
    override fun onReceiveMessageData(context: Context, msg: GTTransmitMessage) {
        val payload = msg.payload
        if (null != payload) {
            val data = String(payload)
            createNotification(data, context)
        }
    }

    // 解决notification只显示一个的问题和不同notification跳转相同界面的问题
    private var notifyId = 0

    /**
     * 自定义创建通知栏
     *
     * @param data
     * @param context
     */
    private fun createNotification(data: String, context: Context) {
        try {
            trojan.debug("originalData: $data")
            val notifyMessageEvent = jsonInit().decodeFromString<NotifyMessageEvent>(data)
            if (Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION).isNotEmpty()) {
                val intent = JumpActivityManager.buildIntent(notifyMessageEvent, context)
                startActivity(intent)
            }
        } catch (e: Exception) {
            trojan.exception(e)
        }
        notifyId += 1
    }

    /**
     * cid 离线上线通知
     *
     * @param context context
     * @param b       b
     */
    override fun onReceiveOnlineState(context: Context, b: Boolean) {
        trojan.debug("onReceiveOnlineState")
    }

    /**
     * 各种事件处理回执
     *
     * @param context      context
     * @param gtCmdMessage gtCmdMessage
     */
    override fun onReceiveCommandResult(context: Context, gtCmdMessage: GTCmdMessage) {
        trojan.debug("onReceiveCommandResult")
    }

    /**
     * 通知到达，只有个推通道下发的通知会回调此方法
     *
     * @param context               context
     * @param gtNotificationMessage gtNotificationMessage
     */
    override fun onNotificationMessageArrived(context: Context, gtNotificationMessage: GTNotificationMessage) {
        trojan.debug("onNotificationMessageArrived")
    }

    /**
     * 通知点击，只有个推通道下发的通知会回调此方法
     *
     * @param context               context
     * @param gtNotificationMessage gtNotificationMessage
     */
    override fun onNotificationMessageClicked(context: Context, gtNotificationMessage: GTNotificationMessage) {
        trojan.debug("onNotificationMessageClicked")
    }
}