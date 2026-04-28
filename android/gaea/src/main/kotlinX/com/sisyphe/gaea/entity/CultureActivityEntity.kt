package com.sisyphe.gaea.entity

import android.os.Parcelable
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文化活动实体
 */
@Serializable
@Parcelize
data class CultureActivityEntity(
    /**
     * 活动编号
     */
    var activityId: String? = null,

    /**
     * 活动标题
     */
    var activityName: String? = null,

    /**
     * 活动开始时间(yyyy-MM-dd HH:mm:ss)
     */
    var activityStartTime: String? = null,

    /**
     * 活动结束时间(yyyy-MM-dd HH:mm:ss)
     */
    var activityEndTime: String? = null,

    /**
     * 活动具体地址
     */
    var addressDetail: String? = null,

    /**
     * 海报图
     */
    var placardImg: String? = null,

    /**
     * 活动状态: 可用值:NOT_START,IN_PROGRESS,PEOPLE_FULL,OVER
     * 活动状态: 1-活动未开始/ 2- 活动进行中/ 3-活动结束
     */
    var activityStatus: String? = null,

    /**
     * 上架状态,可用值:NOT_RELEASE,RELEASED,CANCEL_RELEASE,DELETED
     */
    var publishStatus: String? = null,

    /**
     * 地域属性：1-门店/2-商场中庭/3-商场其它位置/4-商场外
     */
    var areaAttr: String? = null,

    /**
     * 举办城市
     */
    var areaCity: String = "",

    /**
     * 举办省份
     */
    var areaProvince: String? = null,

    /**
     * 头部图
     */
    var headImg: String? = null,

    /**
     * 类型属性：1-签售见面会/2-分享交流会/3-体验互动会/4-书友体验会/5-产品发布会
     */
    var typeAttr: String? = null,

    /**
     * 用户触发长按删除标记位
     */
    var userDelete: Boolean = false,

    /**
     * 是否可以去报名 true/false
     */
    var canApply: Boolean = false,

    /**
     * 是否需要实名报名[true：需要；false：不需要]
     */
    var isRealNameApply: Boolean = false,

    /**
     * 报名须知
     */
    var applyInstructions: String = "",

    /**
     * 背景色
     */
    var backgroundColor: String = "#2C2E3F",

    /**
     * 活动状态展示名称
     */
    var statusTag: String = "",
    /**
     * 活动嘉宾列表
     */
    var guests: ArrayList<CultureDetailResponse.CultureInfoBean.GuestInfo> = arrayListOf(),
    /**
     * 活动作者列表
     */
    var authorInfoList: List<AuthorBean> = arrayListOf(),
    /**
     * 活动回顾照片数量（活动未结束时该字段为0）
     */
    var reviewPhotoNum: Int = 0,
    /**
     * 站点名称
     */
    var stationName: String = "",

    var stationCode: String? = null,

    var addressLocation: AddressLocation = AddressLocation(),

    /**
     * 顶部tabBar 类型  0：本店活动 1：同城活动 2往期活动 3 同城无活动
     */
    var localActivityType: Int = -1


) : Parcelable {
    /**
     * 是否收藏(用于我的收藏界面-做判断)
     */
    var isFavorites: Boolean = true


    @Serializable
    @Parcelize
    data class AddressLocation(
        var distance: String = "",
        var baiDuAddress: AddressInfo = AddressInfo(),
        var gaoDeAddress: AddressInfo = AddressInfo()

    ) : Parcelable {
        @Parcelize
        @Serializable
        data class AddressInfo(var latitude: Double = 0.0, var longitude: Double = 0.0) : Parcelable
    }


}