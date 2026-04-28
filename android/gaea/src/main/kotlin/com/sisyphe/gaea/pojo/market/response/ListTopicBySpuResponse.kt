package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 本书主题
 */
@Serializable
data class ListTopicBySpuResponse(var data: MutableList<TopicListEntity>) : SuperResponse() {

    @Serializable
    data class TopicListEntity(
        /**
         * 包含商品数量
         */
        var amount: String = "0",
        /**
         * 商品封面图片
         */
        var appImgUrl: MutableList<String>? = null,
        /**
         * 完整标签名称：一级分类名/二级分类名/标签名
         */
        var fullTagName: String = "",
        /**
         * 标签编码
         */
        var tagCode: String = "",
        /**
         * 标签名
         */
        var tagName: String = "",
        /**
         * 一级类目code
         */
        var firstCategoryCode: String = "",
    )
}