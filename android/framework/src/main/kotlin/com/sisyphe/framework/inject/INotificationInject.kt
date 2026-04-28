package com.sisyphe.framework.inject

import android.content.Intent

/**
 * 通知栏唤醒
 */
interface INotificationInject {

    fun inject(intent: Intent?)
}