package com.sisyphe.gaea.entity.childrens

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class ChildrenBookResponse(val data: ChildrenBookEntity = ChildrenBookEntity()) : SuperResponse() {

    @Serializable
    data class ChildrenBookEntity(
        val styleConfigs: List<ChildrenTileEntity> = arrayListOf(),
        val bannerList: List<ChildrenBannerEntity> = arrayListOf(),
        val topConfig: TopConfigEntity = TopConfigEntity(),
        val childV2CategoryList: List<ChildrenCategoryEntity> = arrayListOf(),
    ) {

        @Serializable
        data class ChildrenTileEntity(
            val imageUrl: String = "",
        ) : UnionLinkType()

        @Serializable
        data class ChildrenBannerEntity(
            val imgUrl: String = "",
            val title: String = "",
        ) : UnionLinkType()

        @Serializable
        data class TopConfigEntity(
            val imgUrl: String = "",
            val backgroundColor: String = "#FFFFFF",
            /**
             * 1 白色；2 黑色
             */
            val fontColor: Int = 1,
        )

        @Serializable
        data class ChildrenCategoryEntity(
            val childList: ArrayList<ChildrenCategoryEntity> = arrayListOf(),
            val categoryCode: String = "",
            val categoryName: String = "",
        )
    }
}

@Serializable
open class UnionLinkType(
    val linkType: String = "",
    val skipName: String = "",
    val skipValue: String = "",
    val subSkipType: String = "",
    val subSkipValue: String = "",
)

@Serializable
data class ChildrenProductListRequest(
    val pageSize: Int = 10,
    val pageNum: Int = 1,
    val categoryCode: String = "",
)

@Serializable
data class ChildrenProductListResponse(val data: PageEntity<ChildrenProductEntity> = PageEntity()) : SuperResponse() {

    @Serializable
    data class ChildrenProductEntity(
        val appImage: String = "",
        val hasVideo: Boolean = false,
        val appDetailFirstImage: String = "",
        val recommendInfo: String = "",
        val spuType: Int = 1,
        val spuCode: String = "",
        val marketingTagList: List<String> = arrayListOf(),
        val title: String = "",
        val presale: Boolean = false,
        val price: Double = 0.0,
    )
}