package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商品实体
 */
@Serializable
@Parcelize
class GoodsAndAdvertEntity(

    /**
     * 广告图
     */
    var advert: AdvertEntity? = null,
    /**
     * 商品信息
     */
    var goodsInfo: GoodsEntity? = null,

    ) : Parcelable {

    @Parcelize
    @Serializable
    data class AdvertEntity(
        /**
         * 标题
         */
        var title: String = "",
        /**
         * 广告图
         */
        var imgs: MutableList<AdvertImageEntity> = mutableListOf(),
    ) : Parcelable

    @Parcelize
    @Serializable
    data class AdvertImageEntity(
        /**
         * 图片url
         */
        var imgUrl: String = "",
        /**
         * 跳转枚举字符
         */
        var linkType: String = "",
        /**
         * 跳转页面名称
         */
        var skipName: String = "",
        /**
         * 跳转页面值（跳转值）
         */
        var skipValue: String = "",
        /**
         * 跳转子类型
         */
        var subSkipType: String = "",
        /**
         * 跳转值子参数 如主题标签页的分类编码
         */
        var subSkipValue: String = "",
    ) : Parcelable

}