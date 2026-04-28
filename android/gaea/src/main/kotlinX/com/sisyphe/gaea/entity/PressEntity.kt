package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 书籍出版社信息
 */
@Serializable
@Parcelize
data class PressEntity(

    var isbn: String = "",
    /**
     * 出版社code
     */
    var pressCode: String = "",
    /**
     * 出版社名
     */
    var pressName: String = "",
    /**
     * 出版社名-搜索用
     */
    var pressSearchName: String = "",
    /**
     * 出版社类型:出版社/出版品牌
     */
    var pressSearchType: String = "",
    /**
     * 标价
     */
    var price: String = "",
    /**
     * 出版品牌
     */
    var publishBrand: String = "",
    var pressBrand: String = "",
    /**
     * 图书策划公司
     */
    var publishCompany: String = "",
    /**
     * 出版日期
     */
    var publishDate: String = "",
) : Parcelable