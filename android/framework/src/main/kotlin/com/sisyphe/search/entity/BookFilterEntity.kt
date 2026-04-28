package com.sisyphe.search.entity

data class BookFilterEntity(
    var orderByPublishTime: Boolean? = null,
    var orderDesc: Boolean? = null,
    var orderBySoldVolume: Boolean? = null,
    var orderByPrice: Boolean? = null,
    var spuType: Int? = null
)