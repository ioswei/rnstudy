package com.sisyphe.mirror.fragment.sealed

open class StoreType(private val label: String) {
    object RedLabel : StoreType("红标店")
    object GreenLabel : StoreType("绿标店")
    object BlackLabel : StoreType("黑标店")
}
