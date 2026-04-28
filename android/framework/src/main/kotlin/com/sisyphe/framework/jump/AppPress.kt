package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 跳转出版社商品列表
 */
class AppPress : IJumpImpl {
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
        ARouter.getInstance().build(Router.ActivityScope.pressProductActivity)
            .withString(CommonConstant.BundleKey.SEARCH_PRESS_NAME, skipValue)
            .withString(CommonConstant.BundleKey.SEARCH_PRESS_SEARCH_NAME, skipValue)
            .withString(CommonConstant.BundleKey.SEARCH_PRESS_SEARCH_TYPE, subSkipValue)
            .navigation()
    }
}