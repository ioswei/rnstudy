package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 书评跳转,COMMENT_REFTYPE 8:书评，9书摘
 */
class BookComment : IJumpImpl {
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
            .build(Router.ActivityScope.bookExtractActivity)
            .withString(CommonConstant.BundleKey.CATEGORY_ID, skipValue)
            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 8)
            .navigation()
    }
}