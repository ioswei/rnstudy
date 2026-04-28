package com.sisyphe.framework.inject

/**
 * ------外部链接进入APP（类型）跳转-----
 */
enum class ExternalInjectType(val type: String) {

    /**
     * 书单详情
     */
    BOOK_LIST("1"),

    /**
     * 阅历详情
     */
    CALENDAR("2"),

    /**
     * 商品详情
     */
    PRODUCT("3"),

    /**
     * 榜单商品详情
     */
    TOP_LIST_PRODUCT("4"),

    /**
     * 榜单列表
     */
    TOP_LIST("5"),

    /**
     * 个人主页
     */
    PERSONAL_HOMEPAGE("6"),

    /**
     * 镜像店首页
     */
    MIRROR_HOME("7"),

    /**
     * 天地千问卡片页
     */
    QUESTION_CARD("10"),

    /**
     * 榜单首页
     */
    BRAND_HOME("11"),

    /**
     * 作者详情
     */
    AUTHOR_DETAIL("12"),

    /**
     * 文化活动详情
     */
    CULTURAL_ACTIVITIES_DETAIL("13"),

    /**
     * 文化活动场次列表
     */
    CULTURAL_GROUP_LIST("14"),

    /**
     * 城市文化活动列表
     */
    CITY_CULTURAL_LIST("15"),

    /**
     * 积分抽奖
     */
    INTEGRAL_LUCKY_DRAW("16"),

    /**
     * 营销工具
     */
    MARKETING_TOOL("17"),

    /**
     * 视频详情
     */
    VIDEO_DETAIL("18"),

    /**
     * 积分商城
     */
    INTEGRAL_MARKET("19"),

    /**
     * 小王子网页
     */
    PRICE_WEB("20"),

    /**
     * 少儿馆榜单列表网页
     */
    CHILDREN_HALL_BRAND_LIST("21"),

    /**
     * 书摘
     */
    UGC_BOOK_DIGEST("23"),

    /**
     * 书评
     */
    UGC_BOOK_COMMENT("24"),

    /**
     * 独家定制
     */
    EXCLUSIVE_CUSTOMIZATION("25"),

    /**
     * 新书H5
     */
    NEW_BOOK("26"),

    /**
     * 商城首页
     */
    MARKET_HOME("28"),

    /**
     * 秒杀
     */
    SEC_KILL("29"),

    /**
     * 榜单详情
     */
    BRAND_DETAIL("30"),

    /**
     * 活动链接
     */
    ACTIVITY_LINK("31"),

    /**
     * 跳转原生优惠券
     */
    COUPON("33"),

    /**
     * 跳转原生卡包
     */
    MY_CARD("34"),
}