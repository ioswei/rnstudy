package com.sisyphe.framework

import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 跳转商品详情（赠品详情页）
 *
 * @param spuCode spuCode
 * @param storeCode 站点编码
 * @param sourceFrom 来源页面
 * @param sourceFromComponent 来源页面组件
 * 以下字段只有当 isGift = true 时生效
 * @param skuCode skuCode（赠品页面使用）
 * @param isShowShare 是否显示分享按钮（赠品详情页使用）
 * @param isGift 是否是赠品页面
 */
fun jumpGoodsDetails(
    spuCode: String = "",
    skuCode: String = "",
    storeCode: String = "",
    sourceFrom: String = "",
    sourceFromComponent: String = "",
    isShowShare: Boolean = false,
    isGift: Boolean = false
) {
    if (isGift) {
        ARouter.getInstance().build(Router.ActivityScope.productDetailWithGifts)
            .withString(CommonConstant.BundleKey.SPU_CODE, spuCode)
            .withString(CommonConstant.BundleKey.PRODUCT_WITH_SKU_CODE, skuCode)
            .withBoolean(CommonConstant.BundleKey.PRODUCT_WITH_SHARE_NAVIGATOR, isShowShare)
            .navigation()
    } else {
        ARouter.getInstance().build(Router.ActivityScope.COMMODITY_MATERIAL_ACTIVITY)
            .withString(CommonConstant.BundleKey.SPU_CODE, spuCode)
            .apply {
                if (storeCode.isNotEmpty()) {
                    withString(CommonConstant.BundleKey.STATION_CODE, storeCode)
                }
                if (sourceFrom.isNotEmpty()) {
                    withString(CommonConstant.BundleKey.SOURCE_FROM, sourceFrom)
                }
                if (sourceFromComponent.isNotEmpty()) {
                    withString(CommonConstant.BundleKey.SOURCE_FROM_COMPONENT, sourceFromComponent)
                }
            }
            .navigation()
    }
}

/**
 * 跳转逛店商品详情
 */
fun jumpShopAroundGoodsDetails(
    spuCode: String = "",
    stationCode: String = "",
    from: String = "",
    sourceComponent: String = ""
) {
    ARouter.getInstance().build(Router.ActivityScope.storeAroundDetailActivity)
        .withString(CommonConstant.BundleKey.SHOP_AROUND_SPU_CODE, spuCode)
        .withString(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE, stationCode)
        .withString(CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM_PAGE, from)
        .withString(CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM_SOURCE_COMPONENT, sourceComponent)
        .navigation()
}