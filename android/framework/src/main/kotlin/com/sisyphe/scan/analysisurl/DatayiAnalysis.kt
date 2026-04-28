package com.sisyphe.scan.analysisurl

import android.net.Uri
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class DatayiAnalysis : BaseAnalysisUrlParams {
    private var mSearchGoodBlockListener: SearchGoodBlockListener? = null

    override fun analysis(result: String) {
        if (result.contains("stationCode")) {
            try {
                val uri = Uri.parse(result)
                val skuCode = uri.getQueryParameter("skuCode")
                val stateCode = uri.getQueryParameter("stationCode")
                val stationName = uri.getQueryParameter("stationName")
                val curType = when (uri.getQueryParameter("mirrorType")) {
                    MirrorEnum.StoreTypeEnum.WINWILL.name -> {
                        MirrorEnum.StoreTypeEnum.WINWILL.type
                    }

                    "null", null -> {
                        if (stateCode == "HDQB01") {
                            MirrorEnum.StoreTypeEnum.WINWILL.type
                        } else {
                            MirrorEnum.StoreTypeEnum.MIRROR.type
                        }
                    }

                    else -> {
                        MirrorEnum.StoreTypeEnum.MIRROR.type
                    }
                }
                if (skuCode == null && stateCode == null && stationName == null) {
                    intoScanNonSpecifiedTypeActivity(result)
                    return
                }

                mSearchGoodBlockListener?.callback(skuCode, stateCode, curType, stationName)
            } catch (e: Exception) {
                intoScanNonSpecifiedTypeActivity(result)
                e.printStackTrace()
            }
        } else {
            //4.23阅读计划
            ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                .withSerializable(CommonConstant.BundleKey.HYBRID_URL, result)
                .navigation()
        }
    }

    private fun intoScanNonSpecifiedTypeActivity(result: String) {
        ARouter.getInstance()
            .build(Router.ActivityScope.scanNonSpecifiedTypeActivity).withString("path", result).navigation()
    }


    fun setGoodBlockListener(searchGoodBlockListener: SearchGoodBlockListener) {
        mSearchGoodBlockListener = searchGoodBlockListener
    }

    interface SearchGoodBlockListener {
        fun callback(skuCode: String?, stateCode: String?, curType: Int?, stationName: String?)
    }
}