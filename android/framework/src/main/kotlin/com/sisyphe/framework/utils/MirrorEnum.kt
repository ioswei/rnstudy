package com.sisyphe.framework.utils

import com.sisyphe.framework.R


/**
 * 镜像店TAB
 */
class MirrorEnum() {
    /**
     * 镜像店（普通）tab枚举
     */
    enum class Tab2MirrorEnum(
        val index: Int,
        val normalIco: Int,
        val selectedIco: Int,
        val tabName: String
    ) {

        /**
         * 店铺
         */
        MIRROR_STORE(
            STORE_INDEX,
            R.drawable.lib_mirror_store_mirror_ic_store_normal,
            R.drawable.lib_mirror_store_mirror_ic_store_selected,
            "店铺"
        ),

        /**
         * 全部商品
         */
        MIRROR_PRODUCT(
            PRODUCT_INDEX,
            R.drawable.lib_mirror_store_mirror_ic_product_normal,
            R.drawable.lib_mirror_store_mirror_ic_product_selected,
            "全部商品"
        ),

        /**
         * 分类
         */
        MIRROR_CATEGORY(
            CATEGORY_INDEX,
            R.drawable.lib_mirror_store_mirror_ic_category_normal,
            R.drawable.lib_mirror_store_mirror_ic_category_selected,
            "分类"
        ),

        /**
         * 店铺动态
         */
        MIRROR_DYNAMIC(
            DYNAMIC_INDEX,
            R.drawable.lib_mirror_store_mirror_ic_dynamic_normal,
            R.drawable.lib_mirror_store_mirror_ic_dynamic_selected,
            "店铺动态"
        ),
    }

    /**
     * 概念店（问闻书店）tab枚举
     */
    enum class Tab2WinEnum(
        val index: Int,
        val normalIco: Int,
        val selectedIco: Int,
        val tabName: String
    ) {

        /**
         * 店铺
         */
        WIN_STORE(
            STORE_INDEX,
            R.drawable.lib_mirror_store_win_ic_store_normal,
            R.drawable.lib_mirror_store_win_ic_store_selected,
            "店铺"
        ),

        /**
         * 全部商品
         */
        WIN_PRODUCT(
            PRODUCT_INDEX,
            R.drawable.lib_mirror_store_win_ic_product_normal,
            R.drawable.lib_mirror_store_win_ic_product_selected,
            "全部商品"
        ),

        /**
         * 分类
         */
        WIN_CATEGORY(
            CATEGORY_INDEX,
            R.drawable.lib_mirror_store_win_ic_category_normal,
            R.drawable.lib_mirror_store_win_ic_category_selected,
            "分类"
        ),

        /**
         * 上新
         */
        WIN_DYNAMIC(
            DYNAMIC_INDEX,
            R.drawable.lib_mirror_store_win_ic_dynamic_normal,
            R.drawable.lib_mirror_store_win_ic_dynamic_selected,
            "店铺动态"
        ),
    }

    /**
     * 概念店（上海世茂店）tab枚举
     */
    enum class Tab2TravelEnum(
        val index: Int,
        val normalIco: Int,
        val selectedIco: Int,
        val tabName: String
    ) {

        /**
         * 店铺
         */
        TRAVEL_STORE(
            STORE_INDEX,
            R.drawable.lib_mirror_store_travel_ic_store_normal,
            R.drawable.lib_mirror_store_travel_ic_store_selected,
            "店铺"
        ),

        /**
         * 全部商品
         */
        TRAVEL_PRODUCT(
            PRODUCT_INDEX,
            R.drawable.lib_mirror_store_travel_ic_product_normal,
            R.drawable.lib_mirror_store_travel_ic_product_selected,
            "全部商品"
        ),

        /**
         * 分类
         */
        TRAVEL_CATEGORY(
            CATEGORY_INDEX,
            R.drawable.lib_mirror_store_travel_ic_category_normal,
            R.drawable.lib_mirror_store_travel_ic_category_selected,
            "分类"
        ),

        /**
         * 上新
         */
        TRAVEL_DYNAMIC(
            DYNAMIC_INDEX,
            R.drawable.lib_mirror_store_travel_ic_dynamic_normal,
            R.drawable.lib_mirror_store_travel_ic_dynamic_selected,
            "店铺动态"
        ),
    }

    /**
     * 店铺类型枚举
     */
    enum class StoreTypeEnum(
        val type: Int,
        val typeName: String
    ) {
        /**
         * 镜像店
         */
        MIRROR(0, "镜像店"),

        /**
         * 概念店（问闻书店）
         */
        WINWILL(1, "问闻书店"),

        /**
         * 旅行店（上海世茂店）
         */
        TRAVEL(2, "上海世茂店")

    }


    companion object {
        var STORE_INDEX = 0
        var PRODUCT_INDEX = 1
        var CATEGORY_INDEX = 2
        var DYNAMIC_INDEX = 3
    }
}