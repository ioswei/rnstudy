package com.sisyphe.scan.analysisurl

import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.entity.LinkEnums

class ThirtyYearAnalysis : BaseAnalysisUrlParams {
    override fun analysis(result: String) {
        jumpNewAction(
            linkType = LinkEnums.ACTIVITY_LINK.name,
            skipValue = result,
            subSkipType = "",
            subSkipValue = "",
            skipName = "",
            sourceName = ""
        )
    }
}