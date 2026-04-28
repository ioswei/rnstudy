package com.sisyphe.mobile.activity.ext

import androidx.appcompat.app.AppCompatActivity
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.PreferenceViewModel
import com.gaea.viewModel.WorkManagerViewModel

internal interface IMainActivityDelegate {

    fun Delegate.registerJsBridge(activity: AppCompatActivity)

    /**
     * 初始化第三方
     */
    fun initSDK2MainActivity(activity: AppCompatActivity, preferenceViewModel: PreferenceViewModel, singleSensorsDataRequest: Boolean = false)

    /**
     * 初始化启动页应该启动的sdk
     */
    fun initSplashSDK(activity: AppCompatActivity)

    /**
     * 同步系统时间
     */
    fun getSystemTime(focusCardViewViewModel: FocusCardViewViewModel, activity: AppCompatActivity)

    /**
     * 上报设备 id
     */
    fun updateDeviceId(workManagerViewModel: WorkManagerViewModel)

    fun initSensorsData(context: AppCompatActivity, preferenceViewModel: PreferenceViewModel)//, singleRequest: Boolean = false)

    /**
     * 采集位置信息（神策）
     *
     * @param location 位置信息
     */
    fun trackLocation(location: DoubleArray)

    /**
     * 设置用户属性
     */
    fun trackUserProfile()

    /**
     * 设置用户登录后的 UserId 用于绑定设备 ID
     */
    fun trackUserId()

    /**
     * 清空用户ID
     */
    fun clearUserId()

}