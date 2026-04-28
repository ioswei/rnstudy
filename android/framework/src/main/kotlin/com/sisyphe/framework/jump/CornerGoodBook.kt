package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 角落好书
 */
class CornerGoodBook : IJumpImpl {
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
        ARouter.getInstance().build(Router.ActivityScope.productList)
            .withInt(CommonConstant.BundleKey.PRODUCT_CURRENT_CODE, 6)
            .withString(CommonConstant.BundleKey.PRODUCT_CURRENT_NAME, "角落好书")
            .navigation()
    }
}