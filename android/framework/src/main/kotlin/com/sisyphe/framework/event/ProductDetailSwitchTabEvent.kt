package com.sisyphe.framework.event


/**
 * 切换图书商品详情tab
 */
class ProductDetailSwitchTabEvent(val tab: ProductPage)

enum class ProductPage(val index: Int, val nickName: String) {
    PRODUCT(0, "商品"),
    DISCOVER(1, "发现"),
}
