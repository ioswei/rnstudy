package com.sisyphe.mobile

import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.ReadViewModel
import com.gaea.viewModel.WorkManagerViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.event.GrayscaleFilterEvent
import com.sisyphe.toolkit.CommonConstant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import java.util.Calendar


/***
 * 启动页接口后置
 */
object SplashPreRequest : CoroutineScope by MainScope() {

    fun preRequest(workManagerViewModel: WorkManagerViewModel, readViewModel: ReadViewModel, focusCardViewViewModel: FocusCardViewViewModel) {
        //灰度模式
        val configDeferred = async { workManagerViewModel.initWithoutSchedule() }

        //活动配置
        val activityConfigDeferred = async { readViewModel.getActivityConfigWithoutSchedule() }

        //系统时间
        val systemTimeDeferred = async { focusCardViewViewModel.getSystemTimeWithoutSchedule() }

        configDeferred.start()
        activityConfigDeferred.start()
        systemTimeDeferred.start()

        launch(Dispatchers.IO) {
            val configResponse = configDeferred.await()
            val activityConfigResponse = activityConfigDeferred.await()
            val systemTimeResponse = systemTimeDeferred.await()
            withContext(Dispatchers.Main) {
                //处理灰度配置
                when (configResponse) {
                    is RemoteWrapResponse.Success -> {
                        configResponse.response?.data?.let {
                            val enableGrayStyle = it.enabledGreyStyle
                            val enableRealNameAuthn = it.prepaidCardConfig?.enableRealNameAuthn
                            Poseidon.putBoolean(CommonConstant.SpKey.SYSTEM_IS_ENABLEREALNAMEAUTHN, enableRealNameAuthn ?: false)
                            Poseidon.putBoolean(CommonConstant.SpKey.SYSTEM_IS_GRAY_STYLE, enableGrayStyle)
                            if (enableGrayStyle) {
                                EventBus.getDefault().post(GrayscaleFilterEvent(true))
                            }

                            val productQueryConfig = it.productQueryConfig
                            /* 写入是否跳转新商详页 */
                            Poseidon.putBoolean(CommonConstant.SpKey.COMMODITY_MATERIAL_ROUTE, productQueryConfig.enableBookNewProductDetail)

                            val isAiBetaUser = it.aiConfig
                            /* 写入是否是Ai灰度用户 */
                            Poseidon.putBoolean(CommonConstant.SpKey.IS_AI_BETA_USER, isAiBetaUser.isBetaUser)
                        }
                    }

                    is RemoteWrapResponse.Error -> {
                        Poseidon.putBoolean(CommonConstant.SpKey.SYSTEM_IS_GRAY_STYLE, false)
                    }
                }

                activityConfigResponse.response?.let {
                    Poseidon.clear(CommonConstant.SpKey.ACTIVITY_CONFIG_ENTRANCE)
                    Poseidon.putObject(CommonConstant.SpKey.ACTIVITY_CONFIG_ENTRANCE, it.data)
                }

                //处理系统时间
                systemTimeResponse.response?.let {
                    val systemTime = it.data / 1000L
                    val current = Calendar.getInstance().time.time / 1000L
                    val timeDis = current - systemTime
                    Poseidon.putLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, timeDis)
                }
            }
        }
    }





}