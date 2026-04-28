package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 分类商品列表（文创分类）
 */
class AppCulturalClassify : IJumpImpl {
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
        ARouter.getInstance().build(Router.ActivityScope.productCategoryList)
            .withString(CommonConstant.BundleKey.CATEGORY_NAME ,skipName)
            .withString(CommonConstant.BundleKey.CATEGORY_CODE, skipValue)
            .navigation()
    }
}