package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundChildrenRecommendListResponse(var data: ShopAroundChildrenRecommendListItem) : SuperResponse() {

    @Serializable
    data class ShopAroundChildrenRecommendListItem(
        //少儿推荐
        val childrenRcmndResult: ChildrenRcmndResultItem = ChildrenRcmndResultItem(),
        //精选新书
        val curatedRcmndResult: CuratedRcmndResultItem = CuratedRcmndResultItem(),
        //推荐id
        var rcmndId: String = "",
        //推荐请求id
        var rcmndReqId: String = "",

        ) {

        @Serializable
        data class CuratedRcmndResultItem(
            val rcmndBookList: ArrayList<childrenRecommendListItem> = arrayListOf(),
            var lastRequest: Boolean = false
        )

        @Serializable
        data class ChildrenRcmndResultItem(
            val rcmndBookList: ArrayList<childrenRecommendListItem> = arrayListOf(),
            var lastRequest: Boolean = false
        )


        @Serializable
        data class childrenRecommendListItem(
            var appImageUrl: String = "",
            //店内位置
            var storeLocation: String = "",
            //	不感兴趣
            var uninterested: Boolean = false,
            var spuType: Int = 0,
            var spuCode: String = "",
            var collected: Boolean = false,
            //展示标签
            var label: LabelItem = LabelItem(),
            //商品介绍类型,可用值:AI,NORMAL
            var productIntroType: String = "",
            //商品名称
            var title: String = "",
            //商品介绍
            var productIntro: String = "",
            var author: String = "",
            var pressName: String = ""
        )
    }

    @Serializable
    data class LabelItem(
        //	榜单类型. labelType=RANK时有值
        var rankType: String = "",
        //	展示标签类型,可用值:EXCLUSIVE_INFO,POPULARITY_INFO,RANK,RECOMMENDATION_9W,SELL_WELL_INFO
        var labelType: String = "",
        //榜单分类编码. labelType=RANK时有值
        var categoryCode: String = "",
        //	展示标签
        var label: String = "",
    )


}