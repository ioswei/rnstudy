package com.sisyphe.framework.jump

import android.content.Context
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.framework.jumpGoodsDetails

/**
 * 跳转商品详情,根据subSkipType判断跳转到书和文创详情
 */
class AppInnerGoodDetail : IJumpImpl {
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
        if (subSkipType?.isEmpty() == true) {
            // 站内信把跳转类型放在了skipValue里面
            if (skipValue?.contains("&") == true) {
                val urls = skipValue.split("&")
                if (urls.size == 2) {
                    val spuCode = urls[0]
                    jumpGoodsDetails(
                        spuCode = spuCode,
                        sourceFrom = sourceName,
                        sourceFromComponent = sourceNameComponent
                    )
                }
            }
        } else {
            jumpGoodsDetails(
                spuCode = skipValue ?: "",
                sourceFrom = sourceName,
                sourceFromComponent = sourceNameComponent
            )
        }
    }
}