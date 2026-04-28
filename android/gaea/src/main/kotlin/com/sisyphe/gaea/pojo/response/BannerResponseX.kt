package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class BannerResponseX(var data: MutableList<DataBean> = mutableListOf()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class DataBean(

        var id: Int = 0,
        /**
         * 跳转类型 1外部链接 2APP内书单详情 3APP书 4非书 5单场文化活动 6巡回文化活动 7应用内领劵活动 8应用内商品组 9应用内主题
         */
        var skipType: Int = 0,
        /**
         * 175版本跳转类型
         */
        var linkType: String = "",

        var skipValue: String = "",
        /**
         *跳转子类型（如类型1 是文创，还是商品）
         */
        var subSkipType: String = "",
        /**
         *跳转值子参数 如主题标签页的分类编码
         */
        var subSkipValue: String = "",
        var skipName: String = "",
        var imgUrl: String = "",
        var name: String = "",
        var backgroundColor: String = "#FFFFFFFF",
        var fontColor: Int = 0,
        /**
         * 第一张为长方形图片，第二张正方形图片
         */
        var imgUrlList: MutableList<String> = mutableListOf(),

        var bannerType: Int = 0,
        var desc: String = "",

        /**
         * 独家定制展示的banner图片
         */
        var bannerImageUrl: String = "",
    ) : Parcelable
}
