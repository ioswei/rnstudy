package com.sisyphe.gaea.entity.childrens

import android.os.Parcelable
import com.sisyphe.gaea.entity.childrens.response.*
import com.sisyphe.gaea.pojo.response.ChildrenReadPlanResponse
import com.sisyphe.gaea.pojo.response.GetOperationPositionResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 少儿馆首页通用
 */
@Serializable
@Parcelize
data class ChildrenHallHomeEntity(
    /**
     * 列表holder类型
     */
    @Transient
    val modelType: Int = -1,

    /**
     * 首页banner数据
     */
    var bannerDatas: ArrayList<ChildrenHallBannerResponse.BannerData>? = arrayListOf(),

    /**
     * 首页瓷片数据
     */
    var operationData: GetOperationPositionResponse.DataBean? = null,

    /**
     * 首页热门主题
     */
    var hotTopicDatas: ArrayList<ChildrenHotTopicData>? = arrayListOf(),

    /**
     * 重点推荐
     */
    val recommendDatas: ArrayList<ChildrenRecommendData>? = arrayListOf(),

    /**
     * 精选系列 对应宝贝年龄楼层
     */
    var floorDatas: ArrayList<ChildrenHallFloorData>? = arrayListOf(),

    /**
     * 向前阅读
     */
    var futureReadDatas: ArrayList<ChildrenFutureReadData>? = arrayListOf(),


    /**
     * 阅读计划
     */
    var readPlanDatas: ArrayList<ChildrenReadPlanResponse.ChildrenReadPlanEntity>? = arrayListOf(),

    /**
     * 宝贝年龄
     */
    var age: String? = "",


    /**
     * 宝贝code
     */
    var babyCode: String? = "",


    /**
     * 标题
     */
    var titleData: ChildrenMoudleTitleEntity? = null

) : Parcelable


@Serializable
@Parcelize
data class ChildrenMoudleTitleEntity(
    var index: Int = 0,
    var title: String = "",
    var subTitle: String = "",
    var moreText: String = "",

    /**
     * type 1.热门主题   2.重点推荐 3.阅读计划 4.精选系列 5.向前阅读
     */
    var type: Int = 0
) : Parcelable
