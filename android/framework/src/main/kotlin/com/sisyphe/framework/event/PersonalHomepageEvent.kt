package com.sisyphe.framework.event

/**
 * 用户主页
 *
 * @param code 数据类型
 * @param failedState 界面数据状态
 */
data class PersonalHomepageEvent(var code: MessageCode, var failedState: Int? = 0) {

    enum class MessageCode(val code: Int, val message: String) {

        COLLECTION_ARTICLE_NO_DATA(0, "文创收藏无数据"),
        COLLECTION_BOOK_NO_DATA(1, "图书收藏无数据"),
        PERSONAL_HOMEPAGE_PRIVATE_DATA(2, "数据隐私设置"),
        FABULOUS_ARTICLE_NO_DATA(3, "文创点赞无数据"),
        FABULOUS_COMMENT_NO_DATA(4, "评论点赞无数据"),
        COLLECTION_ARTICLE_HAS_DATA(5, "文创收藏有数据"),
        COLLECTION_BOOK_HAS_DATA(6, "图书收藏有数据"),
        FABULOUS_ARTICLE_HAS_DATA(7, "文创点赞有数据"),
        FABULOUS_COMMENT_HAS_DATA(8, "评论点赞有数据"),
        REFRESH_COMMENT_DATA(9, "刷新评论数据"),
        COLLECTION_STATIONERY_NO_DATA(10, "文创收藏无数据"),
        COLLECTION_STATIONERY_HAS_DATA(11, "文创收藏有数据"),

        @Deprecated(
            message = "视频类型合并入动态，该类未使用"
        )
        COLLECTION_VIDEO_NO_DATA(12, "视频收藏无数据"),

        @Deprecated(
            message = "视频类型合并入动态，该类未使用"
        )
        COLLECTION_VIDEO_HAS_DATA(13, "视频收藏有数据"),
        COLLECTION_CULTURE_NO_DATA(14, "文化活动收藏无数据"),
        COLLECTION_CULTURE_HAS_DATA(15, "文化活动收藏有数据"),
        FABULOUS_VIDEO_NO_DATA(16, "点赞视频无数据"),
        FABULOUS_VIDEO_HAS_DATA(17, "点赞视频有数据"),
        COLLECTION_DYNAMIC_NO_DATA(18, "动态收藏无数据"),
        COLLECTION_DYNAMIC_HAS_DATA(19, "动态收藏有数据"),
        FABULOUS_DYNAMIC_NO_DATA(20, "动态点赞无数据"),
        FABULOUS_DYNAMIC_HAS_DATA(21, "动态点赞有数据"),
    }

}