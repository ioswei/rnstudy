package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商城首页通用实体
 */
@Serializable
@Parcelize
data class MarketHomeCommonEntity(
    /**
     * 背景颜色图片
     */
    val colorImg: String = "",
    /**
     * 焦点图
     */
    val focusImg: String = "",
    /**
     * 跳转页面名称
     */
    val skipName: String = "",
    /**
     * 顶部文字图标样式：0黑色，1白色
     */
    val topWordIconStyle: Int = 0,
    /**
     * 跳转类型:
     * 1应用内商品详情
     * 2应用内书单详情
     * 3应用内商品组
     * 4应用内分类
     * 5外部链接
     * 6角落好书
     * 7精品畅销
     */
    val skipType: Int = 0,
    val linkType: String = "",
    /**
     * 跳转值:
     * skip_type=5时,为url，其他为id
     */
    val skipValue: String = "",
    /**
     * 副标题
     */
    val subtitle: String = "",
    /**
     * 标题
     */
    val title: String = "",
    /**
     * 类型:
     * 0展台式
     * 1通屏式
     */
    val type: Int = -1,

    /**
     * 推荐图类型(0系统 1自定义)
     */
    val imgType: Int = -1,
    /**
     * 图片-推荐图，金刚区图片、分类好书-少儿配置图片
     */
    val imgUrl: String = "",

    /**
     *热词名称
     */
    var hotWordsName: String = "",
    /**
     *是否飘红(0否 1是)
     */
    var isRed: Int = 0,
    /**
     *飘红文案
     */
    var redCopywriting: String = "",
    /**
     *跳转子类型（如类型1 是文创，还是商品）
     */
    var subSkipType: String = "",
    /**
     *跳转值子参数 如主题标签页的分类编码
     */
    var subSkipValue: String = "",

    /**
     *特色专区图
     */
    var featuresAreaImg: String = "",

    /**
     *金刚区名称
     */
    var name: String = "",
    /**
     *跳转页面编码
     */
    var skipPageCode: String = "",
    /**
     *跳转页面名称
     */
    var skipPageName: String = "",

    /**
     * 颜色
     */
    var color: String = "",
    /**
     * 0非默认 1默认配置
     */
    var isDefault: Int = 1,
    /**
     * 榜单编码
     */
    var rankCode: String = "",
    /**
     * 榜单名称
     */
    var rankName: String = "",
    /**
     * 榜单描述
     */
    var rankDesc: String = "",
    /**
     *榜单类型,可用值:REAL,WEEK,NEW,CATEGORY,SUBJECT (商城位置只会配置当前5种类型)
     */
    var rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType = BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL,
    /**
     *是否为文创榜
     */
    var isBr: Boolean = false,
    /**
     *是否展示(1-是, 0-否)
     */
    var hasShow: Boolean = false,

    /**
     * 分类编码
     */
    var categoryCode: String = "",
    /**
     * 分类名称
     */
    var categoryName: String = "",
    /**
     * 楼层标题
     */
    var floorTitle: String = "",

    /**
     *频道文案
     */
    var content: String = "",
    /**
     *创建时间
     */
    var createTime: String = "",
    /**
     *关联标签分类
     */
    var relId: String = "",
    /**
     *关联标签名称
     */
    var tagName: String = "",
    /**
     *修改时间
     */
    var updateTime: String = "",
    var id: String = "",

    /**
     * 排序
     */
    var sort: Int = 0,

    /**
     * 作者描述
     */
    var authorDescribe: String = "",
    /**
     * 作者头像
     */
    var authorImg: String = "",
    /**
     * 作者名称
     */
    var authorName: String = "",

    /**
     * 书系名称
     */
    var bookSeriesName: String = "",
    /**
     * 封面图
     */
    var coverImg: String = "",

    /**
     * 封面图
     */
    var pressImg: String = "",
    /**
     * 出版社名称
     */
    var pressName: String = "",

    /**
     * 推荐位配图
     */
    var recommendImage: String = "",

    /**
     * 非接口字段，皮肤url
     */
    var skinUrl: String = "",
    /**
     * 非接口字段，当前是否使用皮肤
     */
    var isSkin: Boolean = false,

    var patchImage: String = "",

) : Parcelable