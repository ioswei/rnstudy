package com.sisyphe.framework.jump

import android.content.Context
import com.sisyphe.framework.jump.impl.IJumpImpl

/**
 * 通用频道馆
 */
class AppGeneralPavilion : IJumpImpl {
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
    }
}