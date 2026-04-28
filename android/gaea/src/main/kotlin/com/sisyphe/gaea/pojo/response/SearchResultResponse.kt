package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class SearchResultResponse(var data: DataBean? = null) : SuperResponse() {
    @Serializable
    data class DataBean(
        /**
         * 文章页结果
         */
        var article: ArticleData?,
        /**
         * 综合页结果
         */
        var comprehensive: ComprehensiveData?,
        /**
         * 商品页结果
         */
        var good: GoodsData?,
        /**
         * 用户页结果
         */
        var user: UserData?,
        /**
         * 是否被限制，如果被限制，表示当前输入内容包含违禁词
         */
        var restricted: Boolean? = true,

        /**
         * 链路，用于abtest埋点
         */
        var trace: String? = ""
    )

    @Serializable
    data class GoodsData(var goodsPage: PageEntity<GoodsEntity> = PageEntity())

    @Serializable
    data class ArticleData(var articlePage: PageEntity<ArticleListInfo> = PageEntity())

    @Serializable
    data class UserData(var userPage: PageEntity<UserEntity> = PageEntity())

    @Serializable
    data class ComprehensiveData(
        /**
         * 商品最佳匹配
         */
        var bastMatchFofGoods: GoodsEntity? = null,
        /**
         * 文章最佳匹配
         */
        var bastMatchForArticle: ArticleListInfo? = null,
        /**
         * 用户最佳匹配
         */
        var bastMatchForUser: UserEntity? = null,
        /**
         * 商品
         */
        var matchFofGoods: MutableList<GoodsEntity>? = null,
        /**
         * 文章
         */
        var matchForArticle: MutableList<ArticleListInfo>? = null,
        /**
         * 用户
         */
        var matchForUser: MutableList<UserEntity>? = null,
    )
}