package com.sisyphe.market.view.themebook.anim


/**
 * 主题找书所有动画时长配置
 */
object AnimConfig {

    /**
     * 点击后复制view按钮展开，回收的速度
     */
    const val COPY_ITEM_SPEED = 500L

    /**
     * 屏幕跟随view镜头速度
     * 一般这个值和按钮张开的速度设置相同
     */
    const val SCREEN_FOLLOW__SPEED = 500L


    /**
     * 子view展开回收出来的速度
     * view 的扩散效果
     */
    const val SPREAD_VIEW_SPEED = 500L

    /**
     * 中心按钮扩散出来的动画速度
     */
    const val CENTER_SPREAD_VIEW_SPEED = 1000L

    /**
     * 按钮点击背景动画扩散速度
     */
    const val BACKGROUND_SPEED = 2000L

    /**
     * 按钮点击背景动画回收速度 幕布大小会影响到显示效果
     */
    const val BACKGROUND_BACK_SPEED = 1280L

    /**
     * 点击按钮动画时长
     */
    const val CLICK_VIEW_ANIM_SPEED = 100L


}