package com.sisyphe.gaea.entity

import android.os.Parcelable
import com.sisyphe.gaea.entity.StoreInfoEntity.DataType
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 门店店铺信息
 */
@Serializable
@Parcelize
data class StoreInfoEntity(
    /**
     * 详细地址
     */
    val addressDetail: String = "",
    /**
     * 所在区编码
     */
    val areaAddress: String = "",
    /**
     * 所在区名称
     */
    val areaAddressName: String = "",
    /**
     * 所在市编码
     */
    val cityAddress: String = "",
    /**
     * 所在市名称
     */
    val cityAddressName: String = "",
    /**
     * 闭店时间
     */
    val closeTime: String = "",
    /**
     * 直线距离 单位公里
     */
    val distance: Float = 0f,
    /**
     * 是否异常站点
     */
    val errStation: Boolean = false,
    /**
     * 纬度 火星坐标系 （GCJ-02）（高德、腾讯使用）
     */
    val glatitude: Double = 0.0,
    /**
     * 经度 火星坐标系 （GCJ-02）（高德、腾讯使用）
     */
    val glongitude: Double = 0.0,
    /**
     * 纬度 百度坐标系 （BD-09）（百度使用）
     */
    val blatitude: Double = 0.0,
    /**
     * 经度 百度坐标系 （BD-09）（百度使用）
     */
    val blongitude: Double = 0.0,
    /**
     * 纬度 GPS坐标系 (WGS-84)
     */
    @Deprecated(
        message = "该坐标系未使用，不提供外部访问",
        level = DeprecationLevel.HIDDEN
    )
    val wlatitude: Double = 0.0,
    /**
     * 经度 GPS坐标系 (WGS-84)
     */
    @Deprecated(
        message = "该坐标系未使用，不提供外部访问",
        level = DeprecationLevel.HIDDEN
    )
    val wlongitude: Double = 0.0,
    /**
     * 开业时间
     */
    val openTime: String = "",
    /**
     * 营业开业时间
     */
    val businessStart: String = "",
    /**
     * 营业结束时间
     */
    val businessEnd: String = "",
    /**
     * 所在省编码
     */
    val provinceAddress: String = "",
    /**
     * 所在省名称
     */
    val provinceAddressName: String = "",
    /**
     * 显示名字（站点名称）
     */
    val showName: String = "",
    /**
     * 是否有库存
     */
    val stock: Boolean = false,
    /**
     * 分享url
     */
    val shareUrl: String = "",
    /**
     * 电话
     */
    val showPhone: String = "",
    /**
     * 站点编码
     */
    val stationCode: String = "",
    /**
     * 开店时长
     */
    val stationLv: Int = 0,
    /**
     * 开店时长文案
     */
    val stationLvText: String = "",
    /**
     * 是否有活动进行中 true：有活动进行中 false：没有，不显示
     */
    val isActivity: Boolean = false,
    /**
     * 门店类型
     */
    val stationType: StationType = StationType.GREEN,
    /**
     * 门店类型文案
     */
    val stationTypeText: String = "",
    /**
     * 镜像店类型
     */
    val mirrorType: MirrorType = MirrorType.DEFAULT,
    /**
     * 是否有地图
     */
    val mapIsRelease: Boolean = false,

    /**
     * 是否显示距离
     */
    @Transient
    var isShowDistance: Boolean = true,
    /**
     * 数据类型
     */
    @Transient
    var type: DataType = DataType.DEFAULT,
    /**
     * 是否显示 “距离最近” 标签
     */
    @Transient
    var isShowNearest: Boolean = false,
    /**
     * 数据类型标题
     */
    @Transient
    var typeTitle: String = "",
    /**
     * 门店数据来源类型
     */
    @Transient
    var storeType: StoreDataFromType = StoreDataFromType.DEFAULT,

    /**
     * 用于活动门店是否是收起的状态，默认为收起的状态 type = [DataType.TYPE_HEADER] 时生效
     */
    @Transient
    var isCollapsed: Boolean = true,
    /**
     *咖啡站点电话
     */
    var coffeeTelephone: String = "",
    /**
     *预售库存数量
     */
    var preSaleStock: Int = 0,

    /**
     * 当前是否有o2o初音未来广告
     */
    var hasGuideAd: Boolean = false,

    /**
     * o2o初音未来广告头像地址
     */
    var guideAdImagePath: String = ""

) : Parcelable {

    enum class StationType {
        /**
         * 绿标店
         */
        GREEN,

        /**
         * 红标店
         */
        RED,

        /**
         * 黑标店
         */
        BLACK,

        /**
         * 主题店
         */
        TOPIC,

        /**
         * 定制店
         */
        CUSTOM,

        /**
         * 快闪店
         */
        FAST,
    }

    enum class MirrorFrom {
        /**
         * 正常页面跳转（非本地活动跳转）
         */
        NORMAL,

        /**
         * 来自本地活动跳转
         */
        MIRRORAD,

    }

    enum class MirrorType {
        /**
         * 标准店
         */
        DEFAULT,

        /**
         * 旅行店
         */
        TRAVEL,

        /**
         * 问闻书店
         */
        WINWILL,
    }

    enum class DataType {

        /**
         * 标题类型
         */
        TYPE_TITLE,

        /**
         * 门店类型
         */
        TYPE_STORE,

        /**
         * 活动门店列表
         */
        TYPE_HEADER,

        /**
         * 页脚类型
         */
        FOOT,

        /**
         * 默认空布局
         */
        DEFAULT,
    }

    /**
     * 数据来源
     */
    enum class StoreDataFromType {

        /**
         * 距离最近
         */
        NEARBY,

        /**
         * 常逛门店
         */
        HISTORY,

        /**
         * 附近全部门店、推荐门店
         */
        DEFAULT,

    }
}