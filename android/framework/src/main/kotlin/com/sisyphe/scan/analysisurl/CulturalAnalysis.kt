package com.sisyphe.scan.analysisurl

import android.net.Uri
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.entity.LinkEnums

class CulturalAnalysis : BaseAnalysisUrlParams {
    override fun analysis(result: String) {
        val uri = Uri.parse(result)
        val activityId = uri.getQueryParameter("activityId")
        jumpNewAction(
            linkType = LinkEnums.SINGLE_ACTIVITY.name,
            skipValue = activityId,
            subSkipType = "",
            subSkipValue = "",
            skipName = "",
            sourceName = ""
        )
    }
}