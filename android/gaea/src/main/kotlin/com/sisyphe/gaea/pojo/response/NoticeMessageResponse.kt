package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
class NoticeMessageResponse(var data: PageEntity<NoticeBean> = PageEntity()) : SuperResponse() {

    @Serializable
    data class NoticeBean(
        var createTime: String = "",
        /**
         * 跳转类型 0：链接； 1：页面； 2：无
         */
        var action: Int = 2,
        var id: Int = 0,
        /**
         * 标题
         */
        var title: String = "",
        /**
         * 内容
         */
        var content: String? = "",
        /**
         * -1：默认不跳转； 0：外部 url； 1：榜单； 2：书单； 3：主题卡片； 5：订单详情； 6：评论； 7：订单-待发货列表；
         * 8：订单-已发货列表； 9：订单-已完成列表； 10：优惠券页面； 13：售后订单消息； 14：补货成功提醒用户； 16：文化活动报名成功页；
         * 17：商品详情； 18：单场文化活动； 19：巡回文化活动；
         */
        var pageType: Int = -1,
        /**
         * 0:未读   1：已读
         */
        var status: Int = 1,
        /**
         * 1：官方消息； 2：会员消息； 5：订单消息； 7：系统消息； 8：评论我的； 9：点赞我的； 10：关注；
         */
        var tag: Int = 0,
        var url: String = "",
        var imageUrl: String = "",
        var linkType: String = "NONE",
    )
}