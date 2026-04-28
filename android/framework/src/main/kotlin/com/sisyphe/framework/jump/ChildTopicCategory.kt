package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 *  LinkEnums.CHILD_TOPIC_CATEGORY.name,
 *  LinkEnums.CHILD_TOPIC_TAG.name
 *  走的相同逻辑
 */
class ChildTopicCategory : IJumpImpl {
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
        if (subSkipType == "10") {
            ARouter.getInstance()
                .build(Router.ActivityScope.childrenGoodsListActivity)
                .withString(
                    CommonConstant.BundleKey.CHILDREN_CATEGORY_AGE_CODE,
                    subSkipValue
                )
                .withString(
                    CommonConstant.BundleKey.CHILDREN_CATEGORY_COMMON_CODE,
                    skipValue
                )
                .withString(
                    CommonConstant.BundleKey.CHILDREN_CATEGORY_COMMON_NAME,
                    skipName
                )
                .withString(
                    CommonConstant.BundleKey.CHILDREN_CATEGORY_PRODUCT_LIST_CUSTOM_TITLE,
                    skipName
                )
                .navigation()
        } else {
            ARouter.getInstance()
                .build(Router.ActivityScope.childrenCategoryProductListActivity)
                .withString(
                    CommonConstant.BundleKey.CHILDREN_CATEGORY_AGE_CODE,
                    subSkipValue
                )
                .withString(
                    CommonConstant.BundleKey.CHILDREN_CATEGORY_COMMON_CODE,
                    skipValue
                )
                .navigation()
        }
    }
}