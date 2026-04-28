package com.sisyphe.framework.inject

/**
 * ------PUSH消息跳转-----
 */
enum class NotificationInjectType(val type: String, val description: String) {

    EXTERNAL_LINK("0", "外部URL"),
    PRODUCT_COLLECTION("1", "榜单"),
    APP_INNER_BOOKLIST("2", "应用内书单详情"),
    THEME_TAG("3", "主题标签页"),
    ORDER("5", "订单详情"),
    COMMENT("6", "评论"),
    COUPON("10", "优惠券页面"),
    AFTER_ORDER("13", "售后订单详情"),
    REPLENISH("14", "提醒补货"),
    ACTIVITY_APPLY_SUCCESS("16", "文化活动报名成功页"),
    APP_INNER_GOOD_DETAIL("17", "应用内商品详情"),
    SINGLE_ACTIVITY("18", "单场文化活动"),
    TOUR_ACTIVITY("19", "巡回文化活动"),
    INTEGRAL_LOTTERY_ACTIVITY("23", "积分抽奖活动"),
    VIDEO_DETAIL("20", "视频详情页"),
    MARKETING_UTIL("21", "营销工具"),
    INTEGRAL_MALL("22", "积分商城"),
    SEC_KILL("29", "秒杀"),
    APP_CALENDAR("39", "惜福阅历"),
    APP_CHILD("40", "少儿馆"),
    APP_CULTURAL_CREATIVITY("41", "文创馆"),
    APP_GENERAL_PAVILION("42", "通用频道馆"),
    APP_BOOK_DASH("43", "新品速递"),
    APP_SUBJECT_SEARCH("44", "主题找书我的主题"),
    APP_CUSTOMIZED("45", "独家定制"),
    APP_STORE_SEARCH_BOOK("46", "门店找书"),
    ACTIVITY_LINK("52", "活动链接"),
    APP_CONTENT_TOPIC("53", "活动链接2"),
    APP_OFFLINE_ORDER("59", "线下订单"),
    APP_MY_CARD_BAG("69", "我的卡包"),
    APP_MAIN_CARD_DETAILS("76", "主卡详情页"),
    APP_FAMILY_CARD_INVITATION_RECORD("77", "亲情卡邀请记录页"),
    APP_FAMILY_CARD_DETAILS("78", "亲情卡详情页"),
    APP_THEME_BOOK_SELECTION("79", "主题找书"),
    INTEGRAL_ORDER("80", "积分订单"),
    BOOK_DETAIL("99", "书籍详情"),
}