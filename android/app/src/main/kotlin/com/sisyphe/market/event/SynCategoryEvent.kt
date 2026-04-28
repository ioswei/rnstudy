package com.sisyphe.market.event

/**
 * 同步店铺分类筛选
 */
data class SynCategoryEvent(val parentCategoryCode: String?, val thirdCategoryCode: String?, val parentPosition: Int = -1, val tagPosition: Int = -1)