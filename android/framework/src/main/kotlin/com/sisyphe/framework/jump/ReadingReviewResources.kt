package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router


/**
 *    LinkEnums.REVIEW_RESOURCES.name,
 *    LinkEnums.READING_REVIEW_RESOURCES.name
 *    使用相同
 */
class ReadingReviewResources : IJumpImpl {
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
        val params = skipValue?.split("&")
        val id = if (!params.isNullOrEmpty()) {
            params[0]
        } else {
            ""
        }
        val type = if (!params.isNullOrEmpty() && params.size > 1) {
            if (params[1] == "1") { /* 书评 */
                8
            } else if (params[1] == "4") { /* 书单 */
                10
            } else if (params[1] == "5") { /* 动态 */
                11
            } else { /* 书摘 */
                9
            }
        } else {
            8
        }
        ARouter.getInstance()
            .build(Router.ActivityScope.bookExtractActivity)
            .withString(CommonConstant.BundleKey.CATEGORY_ID, id)
            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, type)
            .navigation()
    }
}