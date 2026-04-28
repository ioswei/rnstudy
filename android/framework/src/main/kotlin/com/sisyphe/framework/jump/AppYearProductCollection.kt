package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class AppYearProductCollection : IJumpImpl {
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
        val skipValueInt = try {
            skipValue?.toInt() ?: 0
        } catch (ignore: Exception) {
            0
        }
        if (0 < skipValueInt) {
            /*年度榜单*/
            ARouter.getInstance().build(Router.ActivityScope.annualBrandDetailActivity)
                .withInt(CommonConstant.BundleKey.RANK_YEAR_ID, skipValueInt)
                .navigation()
        }
    }
}