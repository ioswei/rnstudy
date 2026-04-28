package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.Router

class Channel : IJumpImpl {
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
        when (skipValue) {
            "APP_CULTURAL_CREATIVITY" -> {
                /* 文创馆 */
                ARouter.getInstance()
                    .build(Router.ActivityScope.culturalMuseumActivity)
                    .navigation()
            }

            "APP_CHILD" -> {
                /* 少儿馆 */
                ARouter.getInstance()
                    .build(Router.ActivityScope.CHILDREN_BOOK_ACTIVITY)
                    .navigation()
            }

            "APP_ANIME" -> {
                /* 动漫馆 */
                ARouter.getInstance()
                    .build(Router.ActivityScope.animeDetailActivity)
                    .navigation()
            }
        }
    }
}