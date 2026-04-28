package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class AuthorBean(
    /**
     * 作者
     */
    var authorName: String = "",

    /**
     * 作者编码
     */
    var authorCode: String = "",

    /**
     * 作者类型：1作者 2译者 3编者 4插画作家 5责任编辑 6编著 7校注 8注释
     */
    var authorType: Int = 0,

    /**
     * 国籍
     */
    var nationality: String = "",

    /**
     * 国籍简写
     */
    var nationalityBrief: String = "",

    /**
     * 国籍类型：1 国籍； 2 朝代
     */
    var nationalityType: Int = 0,

    /**
     * 作者简介
     */
    var authorBrief: String = "",

    /**
     * 代表作
     */
    var masterpiece: String = "",

    /**
     * 笔名类型：0作者名 1别名/曾用名 2译名(废弃) 3外文名 4国内惯称
     */
    var authorNameType: Int = 0,

    /**
     * 笔名
     */
    var authorPenName: String = "",

    /**
     * 状态(0:正常 1:停用)
     */
    var authorStatus: Int = 0,

    /**
     * 性别 0:男 1:女
     */
    var gender: Int = 0,

    /**
     * 出生日期
     */
    var birthDate: String = "",

    /**
     * 逝世日期
     */
    var deathDate: String = "",

    /**
     * 获奖记录
     */
    var awardRecord: String = "",

    /**
     * 是否国外作者 1:是 0 不是
     */
    var isForeigner: Boolean = false,

    /**
     * 作者封面
     */
    var coverImgAddress: String = "",

    /**
     * h5Url
     */
    var h5Url: String = "",

    /**
     * 相关文章数
     */
    var totalArticle: Long = 0L,

    /**
     * 相关商品数
     */
    var totalGoods: Long = 0L,

    var authorNames: ArrayList<AuthorNames> = arrayListOf(),
    /**
     * 国籍相关
     */
    var countryRes: CountryRes = CountryRes(),

    ) : Parcelable {

    @Serializable
    @Parcelize
    data class AuthorNames(
        /**
         * 多作者名
         */
        var authorName: String = "",
        /**
         * 真实姓名:0, 别名/曾用名:1, 译名:2, 外文名:3, 国内惯称:4
         */
        var authorNameType: Int = 0,
    ) : Parcelable

    @Serializable
    @Parcelize
    data class CountryRes(
        var configCountryName: String = "",
        var configCountryType: String = "",
    ) : Parcelable
}