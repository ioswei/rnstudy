package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 应用内商品组
 */
class AppInnerGoodGroup : IJumpImpl {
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
        ARouter.getInstance().build(Router.ActivityScope.groupProductList)
            .withString(CommonConstant.BundleKey.GROUP_CURRENT_CODE, skipValue)
            .withString(CommonConstant.BundleKey.GROUP_CURRENT_NAME, skipName)
            .navigation()
    }
}