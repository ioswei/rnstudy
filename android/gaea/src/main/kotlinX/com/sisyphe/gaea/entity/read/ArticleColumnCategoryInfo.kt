package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章-选择你感兴趣的文章-专栏分类
 */
@Serializable
@Parcelize
data class ArticleColumnCategoryInfo(
    /**
     *分类Id
     */
    var categoryId: Long? = 0,
    /**
     *分类名称
     */
    var categoryName: String? = "",
    /**
     *专栏分类链路，-分隔
     */
    var categoryPath: String? = "",
    /**
     *描述词
     */
    var description: String? = "",
    /**
     *分类排序Id
     */
    var id: Long? = 0,
    /**
     *文章背景图
     */
    var articleBackendImg: String? = "",

    /**
     *频道背景图
     */
    var channelBackendImg: String? = "",

    /**
     * 频道页入口图片
     */
    var displayImage: String? = "",


    /**
     * 等级
     */
    var level: Int? = 0,

    /**
     *下级分类
     */
    var childNodes: MutableList<ArticleColumnCategoryInfo>? = null,


    ) : Parcelable {

    /**
     * 是否选中当前分类
     */
    var isSelected: Boolean = false

}
