package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import com.sisyphe.gaea.entity.AuthorBean
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章-商品信息
 */
@Serializable
@Parcelize
data class ArticleProductInfo(
    /**
     *文章ID
     */
    var articleId: String = "",
    /**
     * 商品图片
     */
    var image: String = "",
    /**
     *商品名
     */
    var name: String = "",
    /**
     *sku编码
     */
    var skuCode: String = "",
    /**
     *商品编码(spu编码)
     */
    var spuCode: String = "",
    /**
     *1书 3非书（文创）
     */
    var spuType: Int = 0,
    /**
     * 是否预售 0非预售，1部分预售，2全部预售
     */
    var advanceSale: Int = 0,
    /**
     * 运营广告
     */
    var operatorAdvertise: String = "",
    /**
     * 出版社
     */
    var press: String = "",
    /**
     * 作者名称
     */
    var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),
    /**
     * spu上架状态： 0 全部下架； 1 部分下架； 2 上架
     */
    var publishStatus: Int = 0,
    /**
     *  是否不可搜索 0:正常 1:不可搜索
     */
    var openSearch: Int? = null,
) : Parcelable
