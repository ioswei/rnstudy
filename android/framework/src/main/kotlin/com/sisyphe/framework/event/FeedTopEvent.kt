package com.sisyphe.framework.event

/**
 * 聚焦和商城feed流，单击所在页面对应的icon回到页面顶部（聚焦点首页icon，商城点购物车icon）
 * @param index 0:聚焦，1商城
 */
class FeedTopEvent(val index: Int)
