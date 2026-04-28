package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class AppContentTopic : IJumpImpl {
    override fun jumpTarget(
        linkType: String,
        skipValue: String?,
        subSkipValue: String?,
        subSkipType: String?,
        skipName: String?,
        sourceName: String,
        sourceNameComponent: String,
        context: Context?,
        block: (linkType: String) -> Unit
    ) {
        ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
            .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
            .withSerializable(CommonConstant.BundleKey.HYBRID_URL, skipValue)
            .withString(CommonConstant.BundleKey.SOURCE_NAME, sourceName)
            .navigation()
    }
}