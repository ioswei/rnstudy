package com.sisyphe.gaea.pojo.read.enum

/**
 * 文章卡片类型
 * 文章类型 book书单 column专栏 blockbuster重磅 rank榜单 topic话题 activity活动
 * 原【故事】【世相】【探索】【乐活】【长大】右上角的标统一改成【专栏】
 * 1话题 2主题=书单 3重磅 4趣谈=专栏 5榜单 6世相=专栏
 */
enum class ArticleCardsType(var type: String, var code: Int, var alias: String) {
    CARD_BOOK("book", 2, "书单"),
    CARD_HEAVY("blockbuster", 3, "重磅"),
    CARD_ACTIVITY("activity", 6, "活动"),
}