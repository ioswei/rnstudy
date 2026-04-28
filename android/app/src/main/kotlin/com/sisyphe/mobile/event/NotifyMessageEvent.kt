package com.sisyphe.mobile.event

import kotlinx.serialization.Serializable

/**
 * ------PUSH(组装通知栏信息)消息跳转-----
 */
@Serializable
data class NotifyMessageEvent(
    var title: String? = null,
    var subTitle: String? = null,
    /**
     * -1 default; 0:外部url 1:榜单; 2:书单; 3:主题卡片; 4:活动; 5:订单详情; 6:评论; 7：订单 待发货列表; 8：订单 已发货列表; 9：订单 已完成列表; 10：优惠券页面;
     * 11：二级分类详情页;12：主题组合详情页; 13：售后订单消息; 14：补货成功提醒用户; 16:活动报名成功; 17：商品详情; 18:单场文化活动; 19:巡回文化活动;23：积分抽奖;
     */
    var pageType: Int? = -1,
    var linkType: String? = "DEFAULT",
    var url: String? = null,
    var content: String? = null,
)