package com.sisyphe.framework.jump.impl

import android.content.Context

interface IJumpImpl {

    fun jumpTarget(
        linkType: String,
        skipValue: String? = "",
        subSkipValue: String? = "",
        subSkipType: String? = "",
        skipName: String? = "",
        sourceName: String = "",
        sourceNameComponent: String = "",
        context: Context? = null,
        block: (linkType: String) -> Unit = {}
    )

}