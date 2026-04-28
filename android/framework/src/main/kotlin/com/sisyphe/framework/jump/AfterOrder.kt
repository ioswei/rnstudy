package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class AfterOrder : IJumpImpl {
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
            .build(Router.ActivityScope.onlineAfterSaleOrderDetail)
            .withString(CommonConstant.BundleKey.AFTER_SALE_ORDERNO, skipValue)
            .withString(CommonConstant.BundleKey.AFTER_SALE_ORDER_STATE, "")
            .navigation()
    }
}