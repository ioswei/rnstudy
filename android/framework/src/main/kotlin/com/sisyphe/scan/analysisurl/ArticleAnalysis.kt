package com.sisyphe.scan.analysisurl

import android.net.Uri
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class ArticleAnalysis : BaseAnalysisUrlParams {
    override fun analysis(result: String) {
        val uri = Uri.parse(result)
        val articleId = uri.getQueryParameter("articleId")
        ARouter.getInstance()
            .build(Router.ActivityScope.bookListDetail)
            .withString(CommonConstant.Args.ARTICLE_ID, articleId)
            .withString(CommonConstant.BundleKey.PRODUCT_SOURCE_FROM, "扫一扫")
            .navigation()
    }
}