package com.sisyphe.framework.event

/**
 * @param 1文章 2阅历 3.1商品(图书) 3.2商品(文创) 4千闻千问
 */
class FinishIntoCommentActivityEvent(val type: String? = "1") {
    companion object {
        const val FINISH_ARTICLE = "1"
        const val FINISH_CALENDAR = "2"
        const val FINISH_BOOK = "3.1"
        const val FINISH_STATIONERY = "3.2"
        const val FINISH_HEAR_ASK = "4"
    }
}