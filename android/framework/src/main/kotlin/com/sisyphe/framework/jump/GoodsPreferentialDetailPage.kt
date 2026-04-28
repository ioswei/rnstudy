package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 少儿馆主题分类
 */
class GoodsPreferentialDetailPage : IJumpImpl {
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
        ARouter.getInstance()
            .build(Router.ActivityScope.goodsPreferentialDetailActivity)
            .withString(CommonConstant.BundleKey.GOODS_ACTIVITY_CODE, skipValue)
            .navigation()
    }
}