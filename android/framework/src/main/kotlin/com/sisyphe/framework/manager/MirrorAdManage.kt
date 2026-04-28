package com.sisyphe.framework.manager

import android.os.Handler
import android.os.Looper
import com.gaea.viewModel.WorkManagerViewModel
import com.poseidon.Poseidon
import com.sisyphe.gaea.pojo.response.MirrorAdConfigResponse
import com.sisyphe.toolkit.CommonConstant
import com.troy.Trojan


/**
 * 首页逛店广告
 * 逛店广告位1、后台配置2、 有新的广告，逛店显示小红点，不显示广告，只有点击到逛店时，小红点消失，广告图再出现
 * 用户关闭广告后，下一次不再出现该广告
 */

class MirrorAdManage {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    /**
     * 广告实体数据
     */
    private var mAssociatedWordEntity: MirrorAdConfigResponse.MirrorAdEntity? = null


    /**
     * 是否已经请求到数据
     */
    @Volatile
    private var mHasRequestAdData = false

    companion object {
        fun getInstance() = InstanceHelper.sSingle
    }


    /**
     * 请求广告配置
     */
    fun requestAdConfig(workManagerViewModel: WorkManagerViewModel, adListener: AdListener) {
        mHasRequestAdData = false
        workManagerViewModel.getMirrorAdConfig().observeForever { response ->
            mHasRequestAdData = true
            response.response?.let {
                mAssociatedWordEntity = response.response?.data
                //当前是否可以显示广告，如果显示过了则不显示，如果未显示，则显示广告
                adListener.getAdCallback(mAssociatedWordEntity)
            } ?: response.errorResponse?.let {
                mAssociatedWordEntity = null
                adListener.getAdCallback(null)
            }
        }
    }


    /**
     * 获取广告数据
     * bean可以为空，为空则不显示广告
     */
    fun getRequestResult(adListener: AdListener) {
        if (mHasRequestAdData) {
            trojan.debug("mHasRequestAdData")
            //已请求到
            adListener.getAdCallback(mAssociatedWordEntity)
        } else {
            trojan.debug("未请求到广告页数据")
            //如果未请求到，则轮询查询结果
            Handler(Looper.getMainLooper()).postDelayed({
                getRequestResult(adListener)
            }, 200)
        }
    }


    /**
     * 已展示过的广告，将不再展示
     */
    fun whetherNeedRequestAd(id: String?): Boolean {
        val mirrorId = Poseidon.getString(CommonConstant.BundleKey.AD_MIRROR_ID)
        trojan.debug("whetherNeedRequestAd id=$id AD_MIRROR_ID=$mirrorId")
        return mirrorId != id
//        return true
    }


    /**
     * 广告回调
     * 可能为null
     */
    interface AdListener {
        fun getAdCallback(bean: MirrorAdConfigResponse.MirrorAdEntity?)
    }


    object InstanceHelper {
        val sSingle = MirrorAdManage()
    }

}