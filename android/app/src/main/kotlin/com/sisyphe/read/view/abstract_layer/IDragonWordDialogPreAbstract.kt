package com.sisyphe.read.view.abstract_layer

import android.view.View
import androidx.appcompat.app.AppCompatActivity

/**
 * 龙字弹窗前置逻辑抽象层
 */
interface IDragonWordDialogPreAbstract {

    val appCompatActivity: AppCompatActivity

    /**
     * 请求龙字解释文案接口
     *
     * @param isUnlocked 是否点亮
     *
     * @param calendarDate 日期
     */
    fun requestCalendarDragonWordExplain(isUnlocked: Boolean, axis: IntArray, calendarDate: String)

    /**
     * 解锁龙字成就
     */
    fun unlockDragonWordAchievement(axis: IntArray, calendarDate: Long)

    /**
     * 计算指定 View 坐标位置
     */
    suspend fun View.calculateAxis(): IntArray

    /**
     * 打开龙字弹窗
     *
     * @param axis 原页面龙字坐标位置（用于模拟转场动画）
     * @param unlocked 是否点亮
     * @param calendarDate 日期
     * @param isToday 判断[calendarDate]日期是否是今天
     */
    fun openDragonWordDialog(axis: IntArray, unlocked: Boolean, calendarDate: Long, isToday: Boolean)

}