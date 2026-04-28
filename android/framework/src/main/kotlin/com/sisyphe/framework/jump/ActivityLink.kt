package com.sisyphe.framework.jump

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router


/**
 *   LinkEnums.ACTIVITY_LINK.name,
 *   LinkEnums.APP_CONTENT_TOPIC
 *   这2个是走的同一个方法
 */
class ActivityLink : IJumpImpl {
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
        if (null != context) {
            /* 部分红米手机，通过浏览器进入该页面，进行二次跳转的时候ARouter失效，所以这里做处理，只针对ActivityWebActivity内部的调用通用跳转 */
            context.startActivity(Intent().apply {
                setClassName(context, "com.sisyphe.mobile.view.ActivityWebActivity")
                putExtras(Bundle().apply {
                    putSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                    putSerializable(CommonConstant.BundleKey.HYBRID_URL, skipValue)
                    putString(CommonConstant.BundleKey.SOURCE_NAME, sourceName)
                })
            })
        } else {
            ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                .withSerializable(CommonConstant.BundleKey.HYBRID_URL, skipValue)
                .withString(CommonConstant.BundleKey.SOURCE_NAME, sourceName)
                .navigation()
        }
    }
}