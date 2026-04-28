package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getPrinceHeader
import com.sisyphe.toolkit.getSecKillHeader

/**
 * 外部链接
 */
open class ExternalLink : IJumpImpl {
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
        if (skipValue == getPrinceHeader()) {
            ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.PRINCE)
                .navigation()
        } else if (true == skipValue?.startsWith(getSecKillHeader())) {
            ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.SEC_KILL)
                .withSerializable(CommonConstant.BundleKey.HYBRID_URL, skipValue)
                .navigation()
        } else {
            ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TURN_URL, skipValue)
                .withString(CommonConstant.BundleKey.TITLE, skipName)
                .navigation()
        }
    }
}