package com.sisyphe.framework.jump


import android.content.Context
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.framework.utils.jumpToMirrorDetail

import com.sisyphe.gaea.entity.StoreInfoEntity
import com.troy.Trojan

/**
 * 镜像店跳转
 */
class AppMirrorStore : IJumpImpl {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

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
        subSkipValue?.split("-")?.let {
            try {
                jumpToMirrorDetail(StoreInfoEntity.StationType.valueOf(it[1]), skipValue!!, "", it[0])
            } catch (e: Exception) {
                trojan.exception(e)
            }
        }
    }
}