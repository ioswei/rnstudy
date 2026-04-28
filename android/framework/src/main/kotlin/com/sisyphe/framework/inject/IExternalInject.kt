package com.sisyphe.framework.inject

import android.content.Intent

/**
 * 外部唤醒
 */
interface IExternalInject {

    fun inject(intent: Intent?)
}