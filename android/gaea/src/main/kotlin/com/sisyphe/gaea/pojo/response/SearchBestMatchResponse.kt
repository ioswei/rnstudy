package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.AdvertisementEntity
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PressEntity
import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.SearchTopEntity
import kotlinx.serialization.Serializable

@Serializable
data class SearchBestMatchResponse(var data: DataBean) : SuperResponse() {

    @Serializable
    data class DataBean(
        var bestMatchForArticle: ArticleListInfo? = null,
        var bestMatchFofGoods: NewSearchResultResponse.DataBean.DataBeanResult? = null,
        var author: AuthorBean? = null,
        var press: PressEntity? = null,
        var intervention: Boolean = false,
        var tagList: MutableList<TagBean>? = null,
        var advertisementRespDTO: AdvertisementEntity? = null,
        var featureModel: SearchTopEntity? = null
    )

    @Serializable
    data class TagBean(
        var amount: Int = 0,
        var appImgUrl: MutableList<String>? = null,
        var firstCategoryCode: String = "",
        var tagCode: String = "",
        var tagName: String = "",
    )
}