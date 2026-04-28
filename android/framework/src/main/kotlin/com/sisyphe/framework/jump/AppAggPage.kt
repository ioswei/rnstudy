package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 重磅聚合页
 */
class AppAggPage : IJumpImpl {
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
            .build(Router.ActivityScope.heavyAggregateActivity)
            .withParcelable(
                CommonConstant.BundleKey.SELECT_TAB,
                when (skipValue) {
                    "goods" -> HeavySelectTab.Heavy
                    "new-book" -> HeavySelectTab.NewBooks
                    "will-publish" -> HeavySelectTab.ComingSoon
                    "valuable-collectible" -> HeavySelectTab.HeightValue
                    "high-popularity" -> HeavySelectTab.HighPopular
                    "exclusive" -> HeavySelectTab.ExclusiveSpecial
                    else -> HeavySelectTab.Heavy
                }
            )
            .navigation()
    }
}