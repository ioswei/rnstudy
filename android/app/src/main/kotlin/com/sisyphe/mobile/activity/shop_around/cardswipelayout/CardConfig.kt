package com.sisyphe.mobile.activity.shop_around.cardswipelayout


/**
 * @author yuqirong
 */
object CardConfig {
    /**
     * 显示可见的卡片数量
     */
    const val DEFAULT_SHOW_ITEM: Int = 3

    /**
     * 默认缩放的比例
     */
    const val DEFAULT_SCALE: Float = 0.1f

    /**
     * 卡片Y轴偏移量时按照14等分计算
     */
    const val DEFAULT_TRANSLATE_Y: Int = 14

    //卡片是否向上叠加
    const val CARD_DIRECTION_IS_UP: Boolean = true

    /**
     * 卡片滑动时默认倾斜的角度
     */
    const val DEFAULT_ROTATE_DEGREE: Float = 15f

    /**
     * 卡片滑动时不偏左也不偏右
     */
    const val SWIPING_NONE: Int = 1

    /**
     * 卡片向左滑动时
     */
    const val SWIPING_LEFT: Int = 1 shl 2

    /**
     * 卡片向右滑动时
     */
    const val SWIPING_RIGHT: Int = 1 shl 3

    /**
     * 卡片从左边滑出
     */
    const val SWIPED_LEFT: Int = 1

    /**
     * 卡片从右边滑出
     */
    const val SWIPED_RIGHT: Int = 1 shl 2
}
