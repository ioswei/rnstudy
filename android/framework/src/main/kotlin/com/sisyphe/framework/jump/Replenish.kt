package com.sisyphe.framework.jump

import android.content.Context
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.framework.jumpGoodsDetails

class Replenish : IJumpImpl {
    override fun jumpTarget(
        linkType: String,
        skipValue: String?,
        subSkipValue: String?,
        subSkipType: String?,
        skipName: String?,
        sourceName: String,
        sourceNameComponent: String,
        context: Context?,
        block: (linkType: String) -> Unit
    ) {
        if (skipValue?.contains("&") == true) {
            val urls = skipValue.split("&")
            if (urls.size == 2) {
                val spuCode = urls[0]
                jumpGoodsDetails(
                    spuCode = spuCode,
                    sourceFrom = sourceName,
                )
            }
        }
    }
}