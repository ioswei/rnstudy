package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.Cache
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 我的收藏
 */
class AppMyCollect : IJumpImpl {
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
            .build(Router.ActivityScope.myFavoritesList)
            .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, Cache.userInfo?.userCode)
            .withInt(CommonConstant.BundleKey.SET_CURRENT_ITEM_INDEX, 0)
            .navigation()
    }
}