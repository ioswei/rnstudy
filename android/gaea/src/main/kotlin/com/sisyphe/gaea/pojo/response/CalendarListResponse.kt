package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class CalendarListResponse(var data: MutableList<CalendarEntity> = mutableListOf()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class CalendarEntity(
        /**
         * SPU code
         */
        var spu: String = "",
        /**
         * spuType
         */
        var spuType: Int = 1,
        /**
         * 书名
         */
        var bookName: String = "",
        /**
         * 书封
         */
        var appImgUrl: String = "",
        /**
         * 书摘
         */
        var excerpt: String = "",
        /**
         * 作者
         */
        var author: String = "",
        /**
         * 出版社
         */
        var press: String = "",

        var id: String = "",
        /**
         * 当天时间戳
         */
        var calendarDate: Long = 0L,
        /**
         * 特殊节假日
         */
        var specialDay: String = "",
        /**
         * 每日一问
         */
        var ask: String = "",
        /**
         * 农历
         */
        var lunarCalendar: String = "",
        /**
         * 历史上的今天
         */
        var todayHistory: String = "",
        /**
         * 评论数
         */
        var commentCount: Int = 0,

        /**
         * 日期对应的每日画题路径
         */
        var url: String? = "",

        /**
         * 中国年
         */
        var chineseEra: String? = "",

        /**
         *评论输入框引导语
         */
        var commentInputBoxGuide: String? = "",

        /**
         *动效文件类型(1-gif, 2-json)
         */
        var effectFileType: Int = 1,

        /**
         *动效文件地址
         */
        var effectFileUrl: String? = "",

        /**
         * 动效延时播放秒数
         */
        var effectLazyOpenSecond: Long = 0,

        /**
         *反馈按钮文案1
         */
        var feedbackButtonOne: String? = "",

        /**
         *反馈按钮文案2
         */
        var feedbackButtonTwo: String? = "",

        /**
         *引导反馈文案
         */
        var feedbackContent: String? = "",

        /**
         *是否启用动效配置
         */
        var hasEffectConfig: Boolean = false,

        /**
         *是否显示阅历反馈
         */
        var hasShowFeedback: Boolean = false,

        /**
         *生肖介绍
         */
        var shengxiaoDescription: String? = "",

        /**
         *生肖标题
         */
        var shengxiaoTitle: String? = "",

        /**
         *生肖图地址
         */
        var shengxiaoUrl: String? = "",

        /**
         *生活提醒
         */
        var chatter: String = "",

        /**
         * 龙字是否点亮
         */
        var isLitUp: Boolean = false,

        /**
         * 特殊动画里面的json名称
         */
        var calendarDateString: String? = "",

        /**
         * 自定义字段文案是否展开或者收起
         */
        var isOpenText: Boolean = false

    ) : Parcelable
}