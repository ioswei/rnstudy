package com.sisyphe.gaea.pojo.response

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundResponse(var data: PageEntity<ShopAroundEntity> = PageEntity()) : SuperResponse() {
    @Serializable
    data class ShopAroundEntity(
        //书封图片URL
        var appImageUrl: String = "",
        //	作者
        var author: String = "",
        //出版社
        var pressName: String = "",
        //	是否已收藏
        var collected: Boolean = false,
        //展示内容
        var label: String = "",
        // 展示标签类型,可用值:EXCLUSIVE_INFO,POPULARITY_INFO,RANK,RECOMMENDATION_9W,SELL_WELL_INFO
        var labelType: String = "",
        //	营销活动列表
        var marketingActivityList: ArrayList<String> = arrayListOf(),
        //	产品价格信息
        var salePrice: String ="",
        //	SPU编码
        var spuCode: String = "",
        //	店铺位置
        var storeLocation: String = "",
        //	商品名称
        var title: String = "",

        var spuType: Int = 0,
    )



    data class LocalShopAroundEntity(
        //书封图片URL
        var appImageUrl: String = "",
        //	作者
        var author: String = "",
        //出版社
        var pressName: String = "",
        //	是否已收藏
        var collected: MutableState<Boolean> = mutableStateOf(false),
        //展示内容
        var label: String = "",
        // 展示标签类型,可用值:EXCLUSIVE_INFO,POPULARITY_INFO,RANK,RECOMMENDATION_9W,SELL_WELL_INFO
        var labelType: String = "",
        //	营销活动列表
        var marketingActivityList: ArrayList<String> = arrayListOf(),
        //	产品价格信息
        var salePrice: String ="",
        //	SPU编码
        var spuCode: String = "",
        //	店铺位置
        var storeLocation: String = "",
        //	商品名称
        var title: String = "",

        var spuType: Int = 0,
    )


}