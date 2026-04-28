package com.sisyphe.search.enum

enum class ComprehensiveEnum(var type: Int) {
    /**
     * 最佳结果
     */
    BEST_MATCH_TITLE(11),
    BEST_MATCH_AUTHOR(12),
    BEST_MATCH_PUBLISHER(13),
    BEST_MATCH_GOODS(14),
    BEST_MATCH_ARTICLE(15),



    /**
     * 最佳结果/可能感兴趣-页脚
     */
    BEST_MAYBE_FOOTER(126),

    /**
     * 匹配-商品
     */
//    MATCH_TITLE_GOODS(31),
    MATCH_GOODS(32),
//    MATCH_FOOTER_GOODS(33),



    /**
     * 匹配-用户
     */
//    MATCH_TITLE_USER(51),
//    MATCH_FOOTER_USER(53),

    /**
     * 广告位
     */
    MATCH_ADVERTISEMENT(61),

    /**
     * 置顶搜索结果
     */
    MATCH_TOP_RESULT(62),

    /**
     * 搜索结果商品指示器
     */
    MATCH_TOP_RESULT_INDICTOR(63),

}