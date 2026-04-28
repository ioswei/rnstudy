package com.sisyphe.framework.jump

import android.content.Context
import com.sisyphe.framework.jump.impl.IJumpImpl

class SearchResult : IJumpImpl {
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
        block.invoke(linkType)
    }
}