package com.sisyphe.gaea.entity.childrens.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 少儿馆首页顶部图片
 */
@Serializable
data class ChildrenHallTopImageResponse(var data: ChildrenTopImageData = ChildrenTopImageData()) :
    SuperResponse() {

    @Serializable
    data class ChildrenTopImageData(var imgUrl: String = "")

}


/**
 * 少儿馆顶部文案
 */
@Serializable
data class ChildrenHallTopCopywritingResponse(var data: String = "") : SuperResponse()


/**
 * 少儿馆首页Banner
 */
@Serializable
data class ChildrenHallBannerResponse(var data: ArrayList<BannerData> = arrayListOf()) :
    SuperResponse() {

    /**
     * @param imgUrl banner图片
     * @param linkType 跳转枚举字符
     * @param skipValue 跳转页面值
     * @param title 标题
     */
    @Serializable
    @Parcelize
    data class BannerData(
        var imgUrl: String = "",
        var linkType: String = "",
        var skipValue: String = "",
        var title: String = "",
        var subSkipType: String = "",
        var subSkipValue: String = "",
        var skipName: String = ""
    ) : Parcelable


}


/**
 * 少儿馆首页热门主题
 */
@Serializable
data class ChildrenHallHotTopicResponse(var data: ArrayList<ChildrenHotTopicData> = arrayListOf()) :
    SuperResponse()

/**
 * 少儿馆热门主题
 * @param imgUrl 图标url
 * @param linkType 跳转枚举
 * @param name 展示名称
 * @param skipValue 跳转页面值
 */
@Serializable
@Parcelize
data class ChildrenHotTopicData(
    var imgUrl: String = "",
    var linkType: String = "",
    var name: String = "",
    var skipValue: String = "",
    var skipName: String = "",
    var subSkipValue: String = "",
    var subSkipType: String = "",
) : Parcelable


/**
 * 少儿馆首页精选系列楼层
 */
@Serializable
data class ChildrenHallFloorResponse(var data: ArrayList<ChildrenHallFloorData> = arrayListOf()) : SuperResponse()


/**
 * 精选系列楼层item 数据
 */
@Serializable
@Parcelize
data class ChildrenHallFloorData(
    /**
     * 标签信息
     */
    var floorLabelInfo: ArrayList<FloorLabelData> = arrayListOf(),
    /**
     * 楼层标题
     */
    var floorMasterTitle: String = "",
    /**
     * 楼层主图
     */
    var floorMasterUrl: String = "",
    /**
     * 副标题
     */
    var floorSecondaryTitle: String = "",
    /**
     *楼层类型（MARKETING：营销样式 STANDARD：标准样式）,可用值:MARKETING,STANDARD
     */
    var floorType: String = "",
    /**
     *跳转枚举字符（对应少儿馆业务：内容形式）
     */
    var linkType: String = "",
    /**
     *跳转页面名称
     */
    var skipName: String = "",
    /**
     * 跳转页面值（跳转值
     */
    var skipValue: String = "",
    /**
     * 排序序号
     */
    var sort: Int = 0,
    /**
     * 跳转子类型（1：文创，3：商品）
     */
    var subSkipType: String = "",
    /**
     * 跳转值子参数 如主题标签页的分类编码
     */
    var subSkipValue: String = "",
    /**
     * 楼层标题与标签颜色 WHITE：白色 BLACK：黑色 ,可用值:WHITE,BLACK
     */
    var titleLabelColour: String = "",


    /**
     * 商品列表，非楼层接口返的字段
     */
    var goods: ArrayList<GoodsEntity> = arrayListOf()
) : Parcelable


/**
 * 精选系列楼层item 标签数据
 * @param id 楼层标签主键id
 * @param labelName 标签名称
 */
@Serializable
@Parcelize
data class FloorLabelData(
    var id: Int = 0,
    var labelName: String = ""
) : Parcelable

