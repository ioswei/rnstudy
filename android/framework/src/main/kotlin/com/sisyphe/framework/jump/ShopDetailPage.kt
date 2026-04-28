package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 重磅聚合页
 */
class ShopDetailPage : IJumpImpl {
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
            .build(Router.ActivityScope.storeAroundDetailActivity)
            .withString(CommonConstant.BundleKey.SHOP_AROUND_SPU_CODE, subSkipValue)
            .withString(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE, skipValue)
            .navigation()
    }
}