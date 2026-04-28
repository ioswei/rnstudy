package com.sisyphe.gaea.event

/**
 * 我的收藏-更新某一个数据状态
 * @param type 类型
 * @param id 对应对象的id
 * @param isCancel 是否是取消操作，如果不是就是添加操作
 */
data class FavoritesEvent(val type: FavoritesType, var id: String? = null, var isCancel: Boolean = false)

enum class FavoritesType(val code: Int, val description: String) {
    ARTICLE(1, "文章"),
    GOODS(2, "商品"),
    CULTURE(3, "文化活动"),
    DYNAMIC(4, "动态"),
}