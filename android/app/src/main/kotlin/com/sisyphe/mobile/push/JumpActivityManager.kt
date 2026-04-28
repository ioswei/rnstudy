package com.sisyphe.mobile.push

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.sisyphe.mobile.activity.IndexActivity
import com.sisyphe.mobile.event.NotifyMessageEvent
import com.sisyphe.toolkit.CommonConstant

/**
 *
 */
object JumpActivityManager {

    fun buildIntent(notifyMessageEvent: NotifyMessageEvent, mContext: Context): Intent {
        val linkType = notifyMessageEvent.linkType.toString()
        val url = notifyMessageEvent.url
        val intent = Intent()
        val bundle = Bundle()
        bundle.putString(CommonConstant.BundleKey.NOTIFICATION_URL, url)
        bundle.putString(CommonConstant.BundleKey.NOTIFICATION_TYPE, linkType)
        intent.setClass(mContext, IndexActivity::class.java)
        intent.putExtras(bundle)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK // 用于service跳转activity
        return intent
    }

}