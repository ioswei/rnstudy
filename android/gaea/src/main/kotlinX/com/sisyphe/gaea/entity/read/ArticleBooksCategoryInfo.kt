package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章-选择你感兴趣的文章-书单
 */
@Serializable
@Parcelize
data class ArticleBooksCategoryInfo(

    var id: Long = 0L,

    /**
     * 分类Id
     */
    var categoryId: Long = 0L,

    /**
     * 分类名称
     */
    var categoryName: String = "",

    /**
     * 层级
     */
    var level: Int = 0,

    /**
     * 是否末级： 0 否； 1 是
     */
    var last: Int = 0,

    /**
     * 频道页入口图片
     */
    var displayImage: String = "",

    /**
     * 备注
     */
    var remark: String = "",

    /**
     * 描述词
     */
    var description: String = "",

    var showImgType: String = "",

    /**
     * 父级分类Id
     */
    var parentCategoryId: Long = 0,

    /**
     * 分类链路，-分隔
     */
    var categoryPath: String = "",

    /**
     * 更新数
     */
    var updateQuantity: Long = 0L,

    /**
     * 书本总数
     */
    var rootArticleBookTotal: Long = 0L,

    /**
     *下级分类
     */
    var childNodes: ArrayList<ArticleBooksCategoryInfo> = arrayListOf(),

    /**
     * 本地字段
     */
    var isSelected: Boolean = false,

    /**
     * 本地字段
     */
    var isAll: Boolean = false,

    /**
     * 本地字段
     */
    var isParent: Boolean = false,

    ) : Parcelable
