package com.sisyphe.scan.analysisurl

import android.net.Uri
import com.sisyphe.framework.jumpGoodsDetails

class GoodsDetailsAnalysis : BaseAnalysisUrlParams {
    override fun analysis(result: String) {
        val uri = Uri.parse(result)
        val skuCode = uri.getQueryParameter("skuCode")
        val spuCode = uri.getQueryParameter("spuCode")
        jumpGoodsDetails(spuCode = spuCode ?: "", skuCode = skuCode ?: "")
    }
}