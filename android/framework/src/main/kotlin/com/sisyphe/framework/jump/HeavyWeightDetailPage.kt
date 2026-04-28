package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.ui.util.getHeavyDetail

/**
 * 重磅详情
 */
class HeavyWeightDetailPage : IJumpImpl {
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
        if (subSkipType?.isEmpty() == true) {
            // 站内信把跳转类型放在了skipValue里面
            if (skipValue?.contains("&") == true) {
                val urls = skipValue.split("&")
                if (urls.size == 2) {
                    val id = urls[0]
                    val commentCode = urls[1]
                    ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                            .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                            .withString(CommonConstant.BundleKey.HYBRID_URL, getHeavyDetail(id.toInt(), commentCode))
                            .navigation()
                }
            } else {
                ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                        .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                        .withString(CommonConstant.BundleKey.HYBRID_URL, getHeavyDetail(skipValue?.toInt() ?: 0))
                        .navigation()
            }
        }

    }
}