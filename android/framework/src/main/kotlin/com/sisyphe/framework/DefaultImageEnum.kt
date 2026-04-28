package com.sisyphe.framework

class DefaultImageEnum {

    /**
     * 默认占位图枚举
     */
    enum class SceneType(val typeKey: String, val code: Int, val sceneName: String) {
        /**
         * Normal 绿标店
         */
        Normal("NORMAL", 0, "默认商品列表"),

        /**
         * Comment 红标店
         */
        Comment("COMMENT", 1, "评论"),

        /**
         * BLACK 黑标店
         */
        Article("ARTICLE", 2, "文章详情"),
    }
}