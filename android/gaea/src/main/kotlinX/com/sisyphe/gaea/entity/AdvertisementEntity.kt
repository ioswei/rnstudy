package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


/**
 * 搜索广告位
 */
@Serializable
@Parcelize
class AdvertisementEntity(
        /**
         * 广告位图片
         */
        var advertisementImgUrl: String = "",

        /**
         * 跳转枚举字符
         */
        var linkType: String = "",

        /**
         * 调转页面名称
         */
        var skipName: String? = "",

        /**
         * 跳转页面值
         */
        var skipValue: String? = "",

        /**
         * 跳转子类型 1 文创 3 商品
         */
        var subSkipType: Int?,

        /**
         * 跳转值子参数，如主题标签页的分类编码
         */
        var subSkipValue: String? = "",

        ) : Parcelable