package com.sisyphe.gaea.pojo.read.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


@Serializable
data class PresaleRecommendResponse(var data: MutableList<DataBean> = mutableListOf()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class DataBean(
        /**
         * 预售状态： 1 创建； 2 开始； 3 取消； 4 结束
         */
        var advanceStatus: Int = 0,
        /**
         * 0-赠品 1-图书 3-文创
         */
        var spuType: Int = 1,
        /**
         * 开始时间
         */
        var advanceTime: String = "",
        /**
         * 商品封面图
         */
        var appImgUrl: String = "",
        /**
         * 前端展示名
         */
        var appShowName: String = "",
        /**
         * 前端展示名
         */
        var frontDisplayName: String = "",
        /**
         * 前端展示名
         */
        var press: String = "",
        /**
         * 新作者对象
         */
        var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),
        /**
         * 结束时间
         */
        var finishTime: String = "",
        /**
         * 最高售价(适用于非书)
         */
        var maxSalePrice: Double = 0.0,
        /**
         * 最高标准价(适用于非书)
         */
        var maxStandardPrice: Double = 0.0,
        /**
         * 最低售价(适用于非书)
         */
        var minSalePrice: Double = 0.0,
        /**
         * 最低标准价(适用于非书)
         */
        var minStandardPrice: Double = 0.0,
        /**
         * 推荐语
         */
        var recommendation: String = "",
        /**
         * 售价(适用于图书)
         */
        var salePrice: String = "0",
        /**
         * 商品名
         */
        var spuName: String = "",
        /**
         *
         */
        var skuCode: String = "",
        /**
         *
         */
        var spuCode: String = "",
        /**
         * 标准价(适用于图书)
         */
        var standardPrice: Double = 0.0,
        /**
         * 商品活动信息
         */
        var goodsActivityDTOS: MutableList<GoodsActivityEntity> = mutableListOf(),
        /**
         * 目前支持：
         * 运营标签（人气、新品）
         * 特色标签（西西弗出品、独家渠道、独家文创）
         */
        var spuSubjectTag: GoodsEntity.SpuSubjectTag? = null,

        ) : Parcelable

}