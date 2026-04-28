package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 全部分类
 */
class Category : IJumpImpl {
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
        if (skipValue == "CATEGORY") {
            ARouter.getInstance()
                .build(Router.ActivityScope.allCategorys)
                .withBoolean(CommonConstant.BundleKey.DEAL_POINT, false)
                .navigation()
        } else {
            ARouter.getInstance()
                .build(Router.ActivityScope.productCategoryList)
                .withString(CommonConstant.BundleKey.CATEGORY_NAME, skipName)
                .withString(CommonConstant.BundleKey.CATEGORY_CODE, skipValue)
                .navigation()
        }
    }
}