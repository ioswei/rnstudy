package com.sisyphe.framework

import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.template.IProvider

interface IProductDetailDialogGlue : IProvider {

    fun glue(dialogEntrance: DialogEntrance, spuCode: String, fm: FragmentManager, sourceName: String, builder: ProductDetailDialogConfig.Builder.() -> Unit = {})

    enum class DialogEntrance {
        /**
         * 商品详情页选择规格
         */
        ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,

        /**
         * 商品详情页赠送按钮
         */
        ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,

        /**
         * 商品详情页加入购物车（无组合商品）
         */
        ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,

        /**
         * 商品详情页加入购物车（有组合商品）
         */
        ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,

        /**
         * 商品详情页立即购买
         */
        ENTRANCE_PRODUCT_DETAIL_PURCHASE,

        /**
         * 商品列表页加入购物车
         */
        ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,

        /**
         * 购物车列表页切换规格
         */
        ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES,

        /**
         * 普通活动详情页加入购物车
         */
        ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART,

        /**
         * 券活动详情页加入购物车
         */
        ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,

        /**
         * 券活动详情页去兑换
         */
        ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,

        /**
         * 文章详情页切换规格
         */
        ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES,

        /**
         * 新人专区   已经废弃
         */
        ENTRANCE_NEWCOMER_ZONE,
    }
}