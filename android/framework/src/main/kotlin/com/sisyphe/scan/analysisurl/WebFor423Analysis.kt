package com.sisyphe.scan.analysisurl

import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class WebFor423Analysis : BaseAnalysisUrlParams {
    override fun analysis(result: String) {
        ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
            .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
            .withSerializable(CommonConstant.BundleKey.HYBRID_URL, result)
            .navigation()
    }
}