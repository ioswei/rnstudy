package com.sisyphe.scan.analysisurl

import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.toolkit.Router

class SpecifiedAnalysis : BaseAnalysisUrlParams {
    override fun analysis(result: String) {
        ARouter.getInstance()
            .build(Router.ActivityScope.scanNonSpecifiedTypeActivity).withString("path", result).navigation()
    }
}