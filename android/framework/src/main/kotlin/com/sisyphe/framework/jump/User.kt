package com.sisyphe.framework.jump

import android.content.Context
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.framework.utils.jumpPersonal

class User : IJumpImpl {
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
        jumpPersonal(userCode = skipValue ?: "")
        block.invoke(linkType)
    }
}