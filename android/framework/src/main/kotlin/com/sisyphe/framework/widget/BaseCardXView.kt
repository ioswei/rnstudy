package com.sisyphe.framework.widget

import com.sisyphe.gaea.entity.read.ArticleDetailHotInfo

interface BaseCardXView {

    /**
     * 刷新实时数据
     */
    fun refreshArticleHot(articleId: String, hotInfo: ArticleDetailHotInfo) {}

}