package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class HeavyDetailResponse(var data: MutableList<HeavyDetailCategoryEntity> = mutableListOf()) : SuperResponse() {

    @Serializable
    data class HeavyDetailCategoryEntity(
        var categoryId: Int = 0,
        var categoryName: String = ""
    )
}


@Serializable
data class HeavyDetailPageResponse(var data: PageEntity<HeavyDetailPageEntity>) : SuperResponse() {

    @Serializable
    data class HeavyDetailPageEntity(
        //背景色
        var backgroundColor: String = "#000000",
        //跳转结束时间戳
        var cardLinkEndTimeStamp: Long = 0L,
        //跳转开始时间戳
        var cardLinkStartTimeStamp: Long = 0L,
        //卡片跳转类型(1-重磅详情页,2-其它页面)
        var cardLinkType: Int = 0,
        //当前用户是否想要
        var currentUserWanted: Boolean = true,
        //封面图
        var imageUrl: String = "",
        var linkType: String = "",
        //发售日历Id
        var releaseCalendarId: Int = 0,
        //发售日期
        var releaseDate: String = "",
        //发售时间戳
        var releaseTimeStamp: Long = 0L,
        //是否显示倒计时
        var enableCountdown:Boolean=false,
        //卖点标签
        var saleTagList: List<String> = mutableListOf(),
        //跳转名称
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: String = "",
        var subSkipValue: String = "",
        var subTitle: String = "",
        //字体颜色(1-白色, 2-黑色)
        var textColor: Int = 1,
        var title: String = "",
        var videoUrl: String = "",
        //	想要人数
        var wantedNum: Int = 0,
    )
}

