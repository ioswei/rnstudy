package com.sisyphe.gaea.pojo.market

import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable


@Serializable
data class FootprintResponse(var data: PageEntity<FootprintListResponse> = PageEntity()) : SuperResponse()

@Serializable
data class FootprintListResponse(
    var createTime: String = "",
    var spuCode: String = "",
    var spuName: String = "",
    var spuType: Int = 1,
    var appImgUrl: String = "",
    var salePrice: Double = 0.0,
    var maxSalePrice: Double = 0.0,
    var minSalePrice: Double = 0.0,
    var goodsActivityDTOS: ArrayList<GoodsActivityEntity> = arrayListOf(),
    var footprintItmType: FootprintItmType = FootprintItmType.ITEM_NORMAL
)

enum class FootprintItmType {

    /**
     * 日期分割 Item
     */
    ITEM_DATE,

    /**
     * 商品 Item
     */
    ITEM_NORMAL,

    /**
     * 页脚
     */
    ITEM_FOOTER,
}

@Serializable
data class FootprintOverviewResponse(var data: FootprintOverview = FootprintOverview()) : SuperResponse()

@Serializable
data class FootprintOverview(
    var timeList: ArrayList<String> = arrayListOf(),
    var totalNumber: Int = 0
)