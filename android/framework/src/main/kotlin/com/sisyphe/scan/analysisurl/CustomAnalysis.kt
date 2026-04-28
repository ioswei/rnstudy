package com.sisyphe.scan.analysisurl

import android.net.Uri
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class CustomAnalysis : BaseAnalysisUrlParams {
    override fun analysis(result: String) {
        val uri = Uri.parse(result)
        val id = uri.getQueryParameter("id")
        ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
            .withString(CommonConstant.BundleKey.CATEGORY_ID, id)
            .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.MARKETING_TOOL)
            .navigation()
    }
}