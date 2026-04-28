package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 文创馆
 */
class AppCulturalCreativity : IJumpImpl {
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
//        ARouter.getInstance().build(Router.ActivityScope.mainActivity)
//            .withInt(CommonConstant.BundleKey.POSITION, 1)
//            .withString(
//                CommonConstant.BundleKey.FRAGMENT_SCOPE,
//                Router.FragmentScope.marketCulturalFragment
//            )
//            .navigation()

        ARouter.getInstance().build(Router.ActivityScope.culturalMuseumActivity)
            .navigation()
    }
}