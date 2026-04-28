package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class SearchOptimumResponse(var data: DataBean) : SuperResponse() {

    @Serializable
    data class DataBean(
        var article: ArticleListInfo? = null,
        var goods: GoodsEntity? = null,
        var user: UserEntity? = null,
    )
}