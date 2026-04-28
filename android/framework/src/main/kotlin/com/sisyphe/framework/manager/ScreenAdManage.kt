package com.sisyphe.framework.manager

import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.WorkManagerViewModel
import com.poseidon.Poseidon
import com.sisyphe.gaea.pojo.response.AdConfigResponse
import com.sisyphe.toolkit.CommonConstant
import java.util.Calendar


/**
 * 广告一天只显示一次，所以通过DAY_OF_MONTH来进行存储，当天显示了广告之后，则不在显示广告
 */
class ScreenAdManage {


    /**
     * 请求广告配置
     */
    private fun requestAdConfig(workManagerViewModel: WorkManagerViewModel) {
        workManagerViewModel.getAdConfig().observeForever { response ->
            var mAssociatedWordEntity: AdConfigResponse.AssociatedWordEntity? = null
            when (response) {
                is RemoteWrapResponse.Error -> {
                    mAssociatedWordEntity = null
                }

                is RemoteWrapResponse.Success -> {
                    mAssociatedWordEntity = response.response?.data
                }
            }

            if (mAssociatedWordEntity != null) {
                Poseidon.putObject(CommonConstant.BundleKey.AD_BEAN, mAssociatedWordEntity)
            } else {
                Poseidon.clear(CommonConstant.BundleKey.AD_BEAN)
            }
        }
    }


    /**
     * 预请求广告数据
     */
    fun preRequestAdData(workManagerViewModel: WorkManagerViewModel) {
        if (whetherNeedRequestAd()) {
            requestAdConfig(workManagerViewModel)
        }
    }


    /**
     * 是否需要请求广告
     * 这里的逻辑是，一天显示一次广告
     * 显示完了则不在显示
     * 除了首次安装不弹，（产品的意思首次安装弹框太多了，影响体验）其余都弹
     */
    fun whetherNeedRequestAd(): Boolean {
        val calendar: Calendar = Calendar.getInstance()
        val nowDay: Int = calendar.get(Calendar.DAY_OF_MONTH)
        val lastShowAdDay = Poseidon.getInt(CommonConstant.SpKey.HAS_SHOW_AD_DAY)
        return lastShowAdDay != nowDay
    }

}