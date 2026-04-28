package com.sisyphe.mobile

/**
 * Activity 堆栈上限维护类
 */
object ActivityStackFilter {

    /**
     * 限制同一个 Activity 堆栈上限（先进先出）
     */
    val fifoFilter = mutableListOf<HashMap<String, Any>>(
        /* 商品详情 */
        hashMapOf("Activity" to "com.sisyphe.market.activity.ProductDetailActivity", "Count" to 3),
        /* 赠品详情 */
        hashMapOf("Activity" to "com.sisyphe.market.activity.ProductDetailWithGiftsActivity", "Count" to 3),
    )

    /**
     * 限制同一个 Activity 堆栈上限（后进先出）
     */
    val lifoFilter = mutableListOf<HashMap<String, Any>>(
        /* 阅历详情 */
        hashMapOf("Activity" to "com.sisyphe.read.activities.CalendarActivity", "Count" to 2),
    )

}