package com.sisyphe.gaea.pojo.response

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundHomeResponse(var data: ShopAroundHomeEntity) : SuperResponse() {
    @Serializable
    data class ShopAroundHomeEntity(
        val bannerList: ArrayList<BannerListEntity> = arrayListOf(),
        //独家专享
        var exclusiveRecommendList: ArrayList<ExclusiveRecommendListItem> = arrayListOf(),
        //常用功能列表
        var functionList: ArrayList<String> = arrayListOf(),
        //	重磅推荐
        var heavyRecommend: HeavyRecommendEntity = HeavyRecommendEntity(),
        //主推商品
        var mainPromotedList: ArrayList<MainPromotedEntity> = arrayListOf(),
        //本店优惠
        var marketingActivityList: ArrayList<MarketingActivityEntity> = arrayListOf(),
        //true：不需要选择标签 false：需要
        var isAIRecommendedBookTagSelected: Boolean = false
    ) {

        @Serializable
        data class BannerListEntity(
            var imgUrl: String = "",
            var linkType: String = "",
            var skipName: String = "",
            var skipValue: String = "",
            var subSkipType: String = "",
            var subSkipValue: String = "",
        )

        @Serializable
        data class ExclusiveRecommendListItem(
            var appImageUrl: String = "",
            var spuType: Int = 1,
        )


        data class LocalExclusiveRecommendListItem(
            var appImageUrl: String = "",
            var spuType: Int = 1,
            val themeColor: MutableState<Color> = mutableStateOf(Color(0xFFFAFAFA))
        )


        @Serializable
        data class HeavyRecommendEntity(
            var appImageUrl: String = "",
            var author: String = "",
            var label: String = "",
            var labelType: String = "",
            var title: String = "",
        )

        @Serializable
        data class MainPromotedEntity(
            var appImageUrl: String = "",
            var author: String = "",
            var title: String = "",
            var spuType: Int = 0
        )

        data class MainPromotedLocalEntity(
            var appImageUrl: String = "",
            var author: String = "",
            var title: String = "",
            var backGround: MutableState<Color> = mutableStateOf(Color(0xFFFAFAFA)),
            var spuType: Int = 0
        )


        @Serializable
        data class MarketingActivityEntity(
            var activityName: String = "",
            var marketingCategory: String = "",
        )

        data class LocalHeavyRecommendEntity(
            var appImageUrl: String = "",
            var author: String = "",
            var label: String = "",
            var labelType: String = "",
            var title: MutableState<String> = mutableStateOf(""),
            var spuType: Int = 0
        )


    }


}