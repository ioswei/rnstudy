package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 搜索基本信息
 */
@Serializable
data class SearchBaseInfoResponse(var data: SearchPageDetailDTO) : SuperResponse() {

    @Serializable
    data class SearchPageDetailDTO(
        var discovery: MutableList<DiscoveryEntity>? = null,
        var searchHistory: MutableList<String>? = null,
    )


    @Serializable
    data class DiscoveryEntity(
        var discoveryGroupTitle: String = "",
        var detailList: MutableList<SearchDiscoveryEntity>? = null,
    )


    @Serializable
    data class SearchDiscoveryEntity(
        /**
         * 词条
         */
        var discoveryKey: String = "",
        /**
         * 商品组id
         */
        var goodsGroupId: String = "",
        /**
         * 商品组名称
         */
        var goodGroupsName: String = "",
        /**
         * 商品类型 1:图书 2:咖啡 3:文创
         */
        var goodType: Int = 1,
        /**
         * 商品id
         */
        var goodsId: String = "",
        /**
         * 商品spu
         */
        var goodsSpu: String = "",
        /**
         * 是否显示热标记
         */
        var hotTag: Boolean = false,
        /**
         * 跳转类型,可用值:11-搜索列表,1-应用内商品详情,3-应用内商品组
         */
        var jumpType: String = "",
        var linkType: String = "",
        var linkResourceId: String = "",
        var linkResourceName: String = "",
        /**
         *跳转值
         */
        var skipValue: String = "",

        var skipName: String = "",

        var tagColor: String = "",
        var tagName: String = ""
    )
}