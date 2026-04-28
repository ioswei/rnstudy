package com.sisyphe.share.bean

class ShareEnum {

    /**
     * 分享样式来源类型(每次添加新的分享，则需要添加对应枚举类型)
     */
    enum class SourceType {
        /**
         * 书单
         */
        BOOKLIST,

        /**
         * 商品
         */
        PRODUCT,

        /**
         * 个人主页
         */
        PERSONAL,

        /**
         * 阅历
         */
        CALENDER,

        /**
         * 评论
         */
        COMMENT,

        /**
         * 镜像店
         */
        MIRROR,

        /**
         * 榜单列表
         */
        @Deprecated("该类型已废弃")
        EXAMPLE_LIST,

        /**
         * 话题列表
         */
        @Deprecated("该类型已废弃")
        SPEAK_SUBJECT,

        MONTH_BRAND_LIST,

        /**
         * 商城榜单列表
         */
        MARKET_EXAMPLE_LIST,

        /**
         * 营销活动
         */
        MARKETING,

        /**
         * 作者详情
         */
        AUTHOR_DETAILS,

        /**
         * 文化活动详情
         */
        CULTURE_DETAIL,

        /**
         * 城市文化活动列表
         */
        CITY_CULTURE_LIST,

        /**
         * 积分抽奖
         */
        INTEGRAL_LUCKY_DRAW,

        /**
         * 视频
         */
        VIDEO,

        /**
         * 营销工具
         */
        MARKETING_TOOL,

        /**
         * 单条书摘合集分享
         */
        SINGLE_BOOK_DIGEST,

        /**
         * 书摘分享
         */
        BOOK_DIGEST,

        /**
         * 书评分享
         */
        BOOK_COMMENT,

        /**
         * 书摘单条评论分享
         */
        BOOK_DIGEST_SINGLE_COMMENT,

        /**
         * 书评单条评论分享
         */
        BOOK_COMMENT_SINGLE_COMMENT,

        /**
         * 独家定制
         */
        EXCLUSIVE_CUSTOMIZATION,

        /**
         * 新品（书）速递
         */
        NEW_BOOK,

        /**
         * 勋章
         */
        USER_MEDAL,

        /**
         *4.23 活动书单
         */
        ACTIVITY_BOOKS,

        /**
         *4.23 活动阅读动态
         */
        ACTIVITY_READ_DYNAMIC,

        /**
         * 文创榜单
         */
        BRAND_CULTURAL,
    }

    /**
     * 海报类型(每次添加新的分享如果需要分享到海报，则需要添加对应枚举类型)
     */
    enum class PosterType {
        /**
         * 主图
         */
        BOOKS,

        /**
         * 多书
         */
        MULTI_BOOKS,

        /**
         * 书单活动类型
         */
        ACTIVITY_BOOKS,

        /**
         * 无书
         */
        UNBOOKS,

        /**
         * 重磅
         */
        HEAVY,

        /**
         * 书
         */
        BOOK,

        /**
         * 书-单海报样式
         */
        BOOK_SINGLE,

        /**
         * 文创
         */
        STATIONERY,

        /**
         * 文创-单海报样式
         */
        STATIONERY_SINGLE,

        /**
         * 礼品
         */
        GIFT,

        /**
         * 个人主页
         */
        PERSONAL,

        /**
         * 镜像店
         */
        MIRROR,

        /**
         * 定制店
         */
        WINWILL,

        /**
         * 上海世茂旅行店
         */
        TRAVEL,

        /**
         * 营销活动
         */
        MARKETING,

        /**
         * 视频
         */
        VIDEO,

        /**
         * 单条书摘合集分享
         */
        SINGLE_BOOK_DIGEST,

        /**
         * 书摘分享
         */
        BOOK_DIGEST,

        /**
         * 书评分享
         */
        BOOK_COMMENT,

        /**
         * 书摘单条评论分享
         */
        BOOK_DIGEST_SINGLE_COMMENT,

        /**
         * 书评单条评论分享
         */
        BOOK_COMMENT_SINGLE_COMMENT,

        /**
         * 少儿馆阅读计划
         */
        CHILDREN_HALL_READING_PLAN,

        /**
         * 活动专用海报类型
         */
        ACTIVITY_LINK,

    }

    /**
     * 分享目的地类型(无需修改)
     */
    enum class DestType {
        /**
         * 微信好友
         */
        LINK_WECHAT,

        /**
         * 微信朋友圈
         */
        LINK_MOMENTS,

        /**
         * 微博（新浪）
         */
        LINK_WEIBO,

        /**
         * 站内好友
         */
        POSTER_INSIDE,

        /**
         * 微信好友
         */
        POSTER_WECHAT,

        /**
         * 微信朋友圈
         */
        POSTER_MOMENTS,

        /**
         * 微博（新浪）
         */
        POSTER_WEIBO,

        /**
         * 下载
         */
        POSTER_DOWNLOAD,

        /**
         * 生成海报
         */
        POSTER,
    }
}